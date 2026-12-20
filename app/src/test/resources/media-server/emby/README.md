# Emby fixtures

Emby answers in the shapes its API reference documents. No real Emby server has been captured
yet: every file is built from the documented schemas, with made-up ids, names, addresses and
tokens (`token-secret`, `user-1`, `192.168.1.20`). Titles and TMDB ids are real films and shows.

Sources:

- R: the REST API reference, `https://dev.emby.media/reference/RestAPI/<Service>/<op>.html`
- D: the API guide, `https://dev.emby.media/doc/restapi/<Page>.html`
- The Emby.SDK OpenAPI 2.0 file (`openapi_v2_noversion.json`)
- The official clients: `MediaBrowser/Emby.ApiClient.Javascript` (`apiclient.js`,
  `connectionmanager.js`) and `MediaBrowser/Emby.ApiClient.Java`

The reference states no server version. Its schemas carry 4.8-era fields (`MarkerType`,
`IntroSkipMode`), so the fixtures say `4.8.10.0`.

| File | Call | Shape from |
|---|---|---|
| `system-info-public.json` | `GET /System/Info/Public` | R SystemService/getSystemInfoPublic (`PublicSystemInfo`) |
| `users-public.json` | `GET /Users/Public`: a bare `UserDto[]` | R UserService/getUsersPublic |
| `authenticate.json` | `POST /Users/AuthenticateByName` with `{"Username","Pw"}` | R UserService/postUsersAuthenticatebyname (`AuthenticationResult`) |
| `views.json` | `GET /Users/{userId}/Views` | R UserViewsService/getUsersByUseridViews; D Browsing-the-Library |
| `movies-page-1.json`, `movies-page-2.json` | `GET /Users/{userId}/Items` paged with `StartIndex`/`Limit` | R ItemsService/getUsersByUseridItems (`QueryResult`, `BaseItemDto`, `UserItemDataDto`) |
| `series-page.json` | the same, `IncludeItemTypes=Series` | same |
| `item-movie.json` | `GET /Users/{userId}/Items/{id}` with `MediaSources` and `Chapters` | R UserLibraryService/getUsersByUseridItemsById; `MediaSourceInfo`, `ChapterInfo` from R postItemsByIdPlaybackinfo |
| `episodes.json` | `GET /Shows/{seriesId}/Episodes?UserId=` | Java client `GetEpisodesAsync` (`ItemsResult`); the reference says "response content unknown" |
| `resume.json` | `GET /Users/{userId}/Items/Resume` | R ItemsService/getUsersByUseridItemsResume |
| `nextup.json` | `GET /Shows/NextUp?UserId=` | R TvShowsService/getShowsNextup |
| `latest-movies.json`, `latest-episodes.json` | `GET /Users/{userId}/Items/Latest`: a bare `BaseItemDto[]` | R UserLibraryService/getUsersByUseridItemsLatest; D Latest-Items |
| `played.json` | `POST /Users/{userId}/PlayedItems/{id}` (`UserItemDataDto`) | R PlaystateService/postUsersByUseridPlayeditemsById |

Units: positions and lengths are ticks, 10,000 to a millisecond. Dates are ISO 8601.

## Not yet confirmed against a real server

1. Whether `/Users/Public`, `/System/Info/Public`, images and stream addresses answer without a
   token (the reference marks every call "requires authentication" as boilerplate).
2. Whether stream and HLS addresses, including HLS segments, accept the `X-Emby-Token` header.
   The client never puts the token in an address; if Emby needs it there, playback needs another
   way, not `api_key`.
3. The exact `AuthenticationResult` JSON (built from the schema, no captured sample).
4. The scheme word of `X-Emby-Authorization`: the official clients send `MediaBrowser`, the
   reference shows `Emby`. The client sends `MediaBrowser`.
5. That `/Shows/{id}/Episodes` answers `{Items, TotalRecordCount}`.
6. That `MediaSourceId`, `PlaySessionId` and the bitrate are accepted on `stream` and
   `master.m3u8` (the guide lists the first two; the reference lists none of them).
7. The case of `ProviderIds` keys (`Tmdb` in the guide); the parser accepts any case.
8. Which server version the reference describes.
9. Whether `IncludeExternalContent` on `/Views` has a default (the client sends `false`).
