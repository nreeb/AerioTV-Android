# Media servers

How AerioTV talks to a person's own media servers. Read this before changing anything under
`core/media/` or `feature/mediaserver/`, and before adding a server type.

Two kinds of server take part:

- **Media server** (Plex today; Emby being added): the person's own library. Its movies and shows
  appear in Movies and TV Shows beside the playlist's, play from the server, and keep their watch
  state on the server.
- **Request server** (Seerr, also Overseerr and Jellyseerr): asks for a title the person does not
  have. Today it signs in only with the Plex account token (`SeerrClient.signIn` posts to
  `/auth/plex`; `SeerrRepository.connect` answers "Sign in to Plex first."), so it needs a Plex
  sign-in. A household with Emby and no Plex needs Seerr's own Jellyfin/Emby or local sign-in.

Everything here costs nothing until someone signs in: no request, no query, no worker.

Paths below are under `app/src/main/java/com/aeriotv/android/` unless they start with `app/` or
`docs/`.

## 1. Map

| Package | What it holds |
|---|---|
| `core/media/server/` | The server-neutral contract: `MediaServerSession`, `ServerModels.kt` (`ServerItem`, `ServerLibrary`, `ServerPage`, `ServerRoute`, `ServerFix`), `QualitySteps` |
| `core/media/plex/` | Plex only: `PlexTransport` (HTTP), `PlexClient` (calls), `PlexParser`, `PlexMediaSession` (the contract for Plex), `PlexAccess` (addresses, routes), `PlexPlayback` (error to fix), `PlexServerCodec` (stored server), watchlist parsing |
| `core/media/seerr/` | The request server: client, parser, store, address rules, `SeerrFinder` (finds it on the home network) |
| `core/media/` | Shared machinery: `MediaServerRepository` (sign-in to session), `MediaServerStore` (encrypted setup per profile), `MediaServerLibrary` (puts server titles into the catalog), `MediaServerWatch` (reports progress), `ServerKeys` (ids), `MediaScope` (profiles), `MediaServerImageInterceptor` (posters) |
| `core/media/state/` | Small pure rules: badges, Continue Watching, marks, pending reports |
| `core/media/match/` | `TitleMatcher`: which playlist title is the same as a server title |
| `core/media/requests/` | Request tracking, the "ready" notice and its worker |
| `core/media/share/` | What travels between devices (section 6) |
| `core/sync/SyncableMarks.kt` | The one checkpoint between local watchlist/hidden marks and sync |
| `feature/mediaserver/` | Screens, view models, and small copy objects (`PlayLabels`, `SourceBadge`, `ServerCopy`, `RequestCopy`) |
| `core/di/MediaServerModule.kt` | Binds transports and endpoints |

## 2. The contract a server type implements

`MediaServerSession` is all that library, watch, playback and screens know about a connected
server. A server type supplies:

1. **Transport**: an interface with one Ktor implementation, so tests can replace the network
   (`PlexTransport` / `KtorPlexTransport`).
2. **Client and parser**: the calls, and parsing that never throws. The rule for a reading call:
   `null` when the server did not answer, answered with an error, or sent something unreadable; an
   empty list means "answered, has none". Callers rely on that difference. Two Plex parsers break
   it today (`PlexParser.libraries` and `servers` return an empty list for an unreadable body); new
   code follows the rule.
3. **Session**: a class implementing `MediaServerSession` that maps the server's ideas onto the
   app's: `ratingKey` is the server's id for a title, `partKey` the file to play,
   `timeline(state, ...)` the progress report, `fixFor(...)` what to do on a playback error,
   `route` and `serverHasPass` what reaching it costs. Where the server has no such idea, return the
   neutral answer (for example `serverHasPass = true` when away-from-home play is always allowed),
   never a guess.
4. **Sign-in and storage**: how the person signs in, and its part of `MediaServerStore`.
5. **Copy**: the server's name in labels and badges (section 7).

Vocabulary the contract inherited from Plex, which another type translates inside its session:

- `ServerItem.lastViewedAt` and `addedAt` are Unix seconds. Convert dates (Emby sends ISO 8601).
- `timeline(state, ...)` receives Plex's states ("playing", "stopped"). A server with separate
  start, progress and stop calls (Emby: play session and media source ids) builds them in its
  session.
- `partKey` is a path the session appends to its own base address in `playbackUrl`.
- Durations and positions are milliseconds. Emby and Jellyfin use ticks (10,000 per millisecond).

The player reaches the server through the video id (`ServerKeys.videoId`, `plex://`): see
`feature/player/ServerQuality.kt`, `SkipIntro.kt`, `WatchProgressViewModel.kt` and
`PlayLabels.isServer`. All of them call `repository.session()`.

The `plex/` package is the reference for the layout. Use the add-media-server skill
(`.claude/skills/add-media-server/SKILL.md`) for the full checklist.

## 3. Ids and keys

`ServerItem.ratingKey` is the server's own id. The rest of the app refers to server titles through
`ServerKeys`:

| Form | Meaning |
|---|---|
| `plex:<ratingKey>` | A movie id for a title only the server has |
| negative Int `-<ratingKey>` | A series id for a show only the server has (series ids are Ints) |
| `plex://<ratingKey>` | The player's video id, so progress goes to the server |
| `plex-thumb:<thumb>` | A stored poster reference; the interceptor turns it into the server's scaled image |
| `m:<id>` / `s:<id>` | Watchlist and hidden-title keys; `ServerKeys.isServerMark` tells whether one names a server-only title |

Rules:

- Stored keys are forever. Existing rows, Continue Watching entries and marks use the forms above,
  so any new form must still read every old one.
- `ServerKeys.isServerMark` must recognize every server key form. A form it misses lets that
  server's titles leak into sync past `SyncableMarks`.
- Never put a server address or token in a stored key or image reference.
- A title can be on several servers and in the playlist at once. Never assume one copy.

### Known single-server assumptions

The code was written for one Plex server. These places assume it, and are the ones to change when
more than one server can be signed in (do not add new ones):

- `MediaServerRepository.session()` returns one session, built from `store.plex`.
- `MediaServerStore` keeps one `PlexSetup` under `plex_*` keys.
- `media_server_item` and `media_server_link` are keyed by `ratingKey` with no server id.
- `ServerKeys` forms carry no server id, and the series id is `-ratingKey`, so two servers' numeric
  ids would collide.
- `MediaServerRepository` takes `PlexTransport`, and `client(): PlexClient` is used directly by
  `PlexWatchlist`, `MediaServerShare`, `PlexAccountSync` and `MediaServerViewModel`.
- `MediaServerImageInterceptor` caches one session.
- `MediaServerLibrary` follows one server; its `clear()` and the single `SERVER_GENERATION` remove
  every server's rows.
- `MediaServerWatch` takes the server id from `store.plex` when sending, and its `flush()` drops
  held reports whose server is not the current one.
- The player hooks (section 2) use one session and the `plex://` video id.
- The request server signs in with the Plex token (top of this file); `SeerrFinder.candidates`
  only knows Plex addresses (and reads `plex.direct` names).
- Settings used for every server are stored under Plex names: `plex_playlist_watch`,
  `plex_per_profile`, `plex_pending_reports`. Keep the names; they are stored keys.
- About twenty places read `store.plex` directly (library, watch, share, Drive, settings, setup
  step, Plex watchlist). Search for `store.plex` to list them.
- Tests mock the concrete `MediaServerRepository` to return a `FakeSession`
  (`MediaServerLibraryTest`).
- Plex-only features with no Emby equivalent: the plex.tv watchlist (`PlexWatchlist`,
  `WatchlistViewModel`, `MediaTabContent`), the first-run step (`ServerSetupStep*`) and the sign-in
  prompt (`PlexSignInPrompt`).
- Text that names Plex: `PlayLabels`, `SourceBadge`, `RequestCopy`, `feature/detail/DetailModel`
  (`SERVER`, "Get on ..."), `ServerSetupStep`, `MediaServerSettingsScreen`,
  `ServerLibraryViewModels`, `PlexSignInPrompt`, `TvMediaTab`, and Plex rows in `SettingsScreen`
  and `SyncSettingsScreen`. Search for `"Plex` and `Plex"` before assuming a list is complete.
- Routes are `media/plex/...` (`ServerRoutes`, `Navigation.kt`). `BadgeKind.of` colors a badge by
  whether its text contains "Plex".

## 4. Library data

`MediaServerLibrary` reads the server's libraries in pages and writes, inside one transaction:

- `media_server_item`: one row per server movie or show, with this account's watch state.
- `media_server_link`: a playlist title that is also on the server (`playlistKey`, `kind`,
  `itemKey`) and the server `ratingKey` it matches.
- Rows in `vod_title` with `generation = MediaServerDao.SERVER_GENERATION` for titles only the
  server has, so the Movies and TV grids read one table. When the playlist has no On Demand, they sit
  under `standaloneKey`.

Matching (`TitleMatcher`) runs here, by TMDB id and then by title and year, never while a screen
draws. A changed entity or index bumps the database version with a `Migration`; users must not lose
data on update.

## 5. Profiles and watch state

- `MediaScope` decides whose sign-in is in use. Off (the default): every AerioTV profile shares the
  default profile's sign-in. On: each non-default profile has its own, under keys with an
  `@prof:<id>` suffix. Read setup through `MediaScope.*Key`, never a bare key.
- A server title's watch state lives on the server. It never enters this device's progress table or
  its sync. A playlist title the server also has keeps its local row and is reported to the server
  as well.
- Only a profile whose account it is reports watching (`MediaScope.reportsForCurrent()`).

## 6. Sync, sharing and old apps

Devices in one household run different versions and platforms (Android, Apple, Roku, with and
without this feature). An app without the feature must ignore everything here and keep working.

- Setup travels in the `mediaServers` category of Dispatcharr Sync and in Google Drive's
  `media_servers.v1.json` (`docs/DispatcharrSyncSchema.md` section 4.14). `SharedSetup` lists each
  part's known fields; unknown parts and fields are kept on write. A new server type adds a new
  part; it never changes an existing part's meaning.
- The shared setup parts (`plex`, `seerr`, ...) hold no tokens or passwords. A profile's Plex
  sign-in travels as its own part, `plexAccount` (`PlexAccountPart`), inside the same
  `mediaServers` category; `core/sync/dsync/DsyncAtRest` seals that part's token at rest, by name.
  In Google Drive it is `plexSignIn` in `media_servers.v1.json`, only with the Credentials item on.
  Another server type's sign-in follows the same pattern: its own account part, added to
  `DsyncAtRest`, and its Drive field behind Credentials. Never a password. A device that receives a
  setup without a sign-in shows "Sign in to finish" and makes no server call.
- Never put server-only titles, tokens or new setting names into existing shared categories or Drive
  files. Watchlist and hidden-title lists pass through `SyncableMarks` both ways;
  `SyncableMarksGuardTest` fails the build if sync code reads them another way.
- Cross-app cases live in `app/src/test/resources/media-server/sync-cases.json` and
  `title-match-cases.json`. The same files are in the Apple and Roku repos; change all three together.

## 7. Copy, badges and play buttons

- With one media server set up, labels name it: "On Plex", "Play from Plex", "Get on Plex". With
  several, the request button is a plain "Request" (the request server decides where it lands), and
  the title page shows one play button per server that has the title, each named.
- A new server type adds badges and play buttons. It does not move, restyle or add screens unless a
  maintainer asks for it.
- `BadgeKind.of` picks a badge color from the badge text. A new label must map to the right kind,
  with a test.
- Wording is the same in the Android, Apple and Roku apps. Say in the PR when a change needs a
  counterpart there.

## 8. Security

- Tokens and server addresses are encrypted at rest with `CredentialCipher`.
- Tokens travel in headers (`playbackHeaders()`, `X-Plex-Token`), never in an address, a log or a
  stored key. If a player or Cast receiver cannot send headers, say so in the PR and keep the token
  out of logs.
- `core/debug/LogSanitizer.kt` masks known token headers and query names. A new token shape
  (header, query name or JSON field) is added there with a test, like `LogSanitizerPlexTest`.
- Server-supplied text and images are untrusted. Posters load through the interceptor, which keeps
  the address and token out of the cache key.

## 9. Tests and mocks

No developer is expected to own any media server. Quality comes from mocks at three levels; see the
media-server-mocks skill (`.claude/skills/media-server-mocks/SKILL.md`).

- **Fixtures**: real-shaped server answers in `app/src/test/resources/media-server/<type>/`, read
  with `MediaFixtures`.
- **Fake transports**: each client test replaces the transport and checks what was sent (method,
  address, headers) as well as what came back. `LocalHttpServer` tests the real Ktor transport on
  loopback.
- **Fakes of the contract**: `core/media/testing/FakeSession` (a server in memory that records every
  report), `FakeMediaServerDao`, and `MediaTesting` (in-memory DataStore, readable cipher, clock,
  profile switching, `resetGlobals()`).

Coverage floors per area are in `scripts/media-server-coverage.py`: 95% for clients, parsers and
rules (including `core/media/server`), 95% for `core/media/share`, 90% for `core/media` itself, 85%
for `feature/mediaserver`. Run it locally before a PR (commands below); a CI workflow may run it
too. Floors are raised, never lowered to make a change pass. A new package (for example
`core/media/emby`) is not counted until it is added to `AREAS` in that script.
`core/sync/SyncableMarks.kt` is outside these areas; `SyncableMarksGuardTest` holds it instead.

Performance is held to exact budgets (`MediaServerBudgetsTest`: requests per refresh, nothing
before sign-in, nothing rewritten when nothing changed), timing baselines
(`MediaServerBenchmarkTest`) and the query-plan snapshots. See `docs/Performance.md`.

Known limits of the fakes: `FakeSession` returns null for `recentlyAdded` and `introMarker`, and
its `route` and `serverHasPass` are fixed. Extend it rather than working around it.

```bash
./gradlew :app:testGithubDebugUnitTest --tests 'com.aeriotv.android.core.media.*'
./gradlew -Pcoverage :app:testGithubDebugUnitTest :app:createGithubDebugUnitTestCoverageReport
python3 scripts/media-server-coverage.py
```

## Keeping this current

A change that makes this file, `.claude/rules/media-server.md` or the media server skills wrong
fixes them in the same PR.
