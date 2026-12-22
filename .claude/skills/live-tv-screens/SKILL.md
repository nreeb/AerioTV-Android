---
name: live-tv-screens
description: Rules and building blocks for anything people see of Live TV - the guide grid, the Broadcast style and Channel Preview banner, the channel list, loading, empty and error states, the player's status line and failure cards, the mini player, badges, clock and time text, and TV remote focus. Use when adding or changing a Live TV or player screen, row, label, card or button, or when checking how one looks on a TV.
---
# Live TV screens

`docs/guide-semantics.md` sections 6 and 7 hold the guide's focus and drawing rules for every app;
change a rule there first. This is how to apply them on Android.

## Before building
- Anything people would notice (a row, card, layout, setting, wording, color) needs a mockup, phone
  and TV, and the maintainer's yes before any code. The Apple app has the same screens: look at how
  it does it first, and say in the PR what it needs.
- Most TVs here run the guide in the Broadcast style with Channel Preview on. Check that
  combination, not only the default.

## The guide's looks (two settings, four combinations)
| Setting (Settings > Live TV) | Stored as | Read in |
|---|---|---|
| Guide Style: Classic or Broadcast | `GuideStyle` (`AppPreferences.guideStyle`, per device) | the guide style composition local (`core/ui/ArtworkCorners.kt`), in `GuideGrid.kt` and `GuideScreen.kt` |
| Layout: Basic or Channel Preview (TV only) | `AppPreferences.liveTvLayout`, "basic" or "preview" | `previewMode` in `GuideScreen.kt` |
| Guide Colors: Auto, Theme, Studio | `GuideColors` | `guideStudioActive`, `guideStudioPalette` |

- Broadcast: rounded tiles with a gutter, one line per cell (title, episode, a NEW or LIVE flag
  chip at the right edge), time only in the header. Turning it on with the untouched default theme shows the Primetime theme
  on this device only (`AppPreferences.displayedTheme`); it never writes the synced theme.
- Channel Preview: `GuidePreviewBanner` above the grid shows the focused program; cells keep title
  and tags. `GuideScreen.kt` lifts the banner by `GuidePreviewBanner.tvLift`, and `MainScaffold.kt`
  places `TvRemoteHintStrip` in the band above it from `GuidePreviewBanner.firstTextInset`. Move one
  and you must check the other at 1080p. The strip is one line that ends in an ellipsis when it
  runs out of room; `GuideHintStripWidth` gives it the whole row unless the corner mini player
  shares its band (with the banner on, the mini sits under the strip). Check it with the mini up.
- The grid draws each visible row in one canvas pass (`GuideGrid.kt`); cells are not composables.
  Text is measured there, so a new line of text is a measure, a width rule and a draw, in each of
  the Broadcast, Preview and Basic branches.
- What the draw pass needs is cached and bounded, never built per frame: cell text per row in
  `GuideGrid.kt`, the time header's labels in `SlotLabelCache`, channel logos in `GuideLogoCache`
  (one per process, so logos survive a trip to the player; `GuideLogoBudget` decides what it drops).
- `MainScaffold.kt` reads the playlist state through `ScaffoldPlaylistState`: only channels, the
  playlist row and the two loading flags reach its composition. A new field it needs goes there.
- Row height, rail width and hour width scale with the person's Display Scale
  (`tvComfortScale` in `GuideScreen.kt`). Try 0.85 and 1.75.

## States
Every Live TV surface has all of these. The guide and the channel list share the same notices
(`feature/livetv/EmptyGroupNotice.kt`), so they read the same:
- **Loading**: `GuideLoadingNotice`, only while nothing is shown yet; `GuideLoadingMoreNotice` in the
  time header while later channels are still being built. A refresh keeps what is on screen.
- **Empty**: `EmptyGroupNotice` ("No Channels in This Group" or "No Matches"). It sits inside the
  list so the grid keeps a focusable node, and it never takes focus by itself; its header comment
  says why. Keep both.
- **Error**: `LaunchErrorNotice` ("Connection Error", a reason, Try Again), only when nothing is
  loaded. With channels on screen a failed refresh is a line, not a replacement.
- **Player chrome**: no engine or container names. The "ExoPlayer · TS" readout is the PLAYER
  line of the Stream Info sheet, not a badge; the format badge (resolution, frame rate) stays.
- **Player status**: `LiveFailoverStatusOverlay` (`LoadingDetailLine.kt`) for "Reconnecting",
  "Trying another stream" and the received-bytes line; multiview tiles use `TileLiveStatus`.
- **Player failure**: the cards at the end of `PlayerScreen.kt` (Channel Unavailable, Catch-up
  Unavailable, Channel Not Available, No Stream Assigned) and `ConnectionLimitCard`. Every failure
  ends in one of them or in a status line; a black picture with nothing on it is a bug.

## Words
| Text | From |
|---|---|
| Why playback failed, and what to do | `PlaybackFailureCopy.text`, by `FailureCategory`; before a player exists, `PrePlayFailure` |
| A sentence the server sent | `PlaybackFailureCopy.serverCardText` and `PlaybackFailureCopy.statusLine`: quoted as "Server: ..." only when `PlaybackFailureCopy.safeServerReason` passes it |
| Connection limit, rejected key, rate limit | `DispatcharrConnectionLimit.Notice`, `StreamGate.countdownNotice` |
| A failed manual refresh, a held list | `HeldListCopy` |
| Why a playlist load, refresh, test or switch failed | `PlaylistErrorCopy`: a fixed sentence by kind of failure, never the error's own text |
| Search results | `LiveSearchCopy` |
| Clock and guide times | `ClockFormat` (one mode for the whole app): `ClockFormat.short` for a time, `ClockFormat.range` for a start and end. No other pattern, in the header, a cell, the banner or the player |
| Program flags (LIVE, NEW, PREMIERE, FINALE, REPEAT) | `epgFlagsOf`, drawn by `EpgFlagBadge`, and by the grid's canvas from the same numbers (`EpgBadgeStyle`): one chip shape everywhere. A person can hide each kind (`core/ui/EpgBadges.kt`) |

- Never show an exception's message, a URL, an address or a host: a screenshot must not expose a
  person's server. `LogSanitizer.redact` removes credentials only, not hosts.
- Same wording as the Apple app. US spelling ("program"). Copy says AerioTV.

## TV remote
- In the guide the grid is the one focus owner: `GuideGridState` resolves every key and the canvas
  draws the result (a flat 2 dp white border, no scale). Do not add focusable children inside it.
  A focused cell too narrow for its title is drawn as a wider label tile over its neighbors
  (`FocusedSliver`), so the focused cell always says what it is.
- Everywhere else every action is reachable with D-pad and Back alone, and everything focusable
  shows it: `dpadFocusRing` (pass `onFilled = true` on an accent-filled button) and `tvFocusScale`.
  A plain Material button has no ring a person can see from the couch. A button on a playback
  failure or notice card takes `Modifier.failureCardFocusRing()` (`FailureCardFocus.kt`).
- Stacked rows use `tvFocusRow` with a `TvFocusRow` each; an item that is not composed cannot take
  focus (`TvKeepEntryOnScreen`).
- When the focused control goes away (a card replaces the picture, Retry works), wait a frame and
  focus what replaces it. Only a change seen on screen may move the remote.
- Back follows the ladder in `docs/guide-semantics.md` section 6; with the mini player up see
  `TvMiniPlayerBackTest`.

## Text on a TV
The TV canvas is 960 x 540 dp at density 2, so 1 sp is 2 px at 1080p, and the theme's type is the
phone scale times 0.9 (`ui/theme/Type.kt` explains why it must not be scaled up). In the guide
today reading text is 10 to 11 sp (banner lines, rail names), cell titles larger; the smallest text
is the hint strip at 9 sp and flag lettering at 7.5 sp. There is no declared floor in code. For new
text: nothing a person must read under 10 sp before their own scale, nothing at all under what
its neighbors use, and measure it at Display Scale 0.85.

## Prove it
- Pure state and layout: `GuideGridStateTest`, `RailBandSlotsTest`, `PickerKeyActionTest`,
  `ChromeCardPlacementTest`, `PlaybackFailureCopyTest`, `HeldListCopyTest`, `PlaylistErrorCopyTest`,
  `ClockFormatTest`, `EpgBadgeStyleTest`, `FocusedSliverTest`, `GuideHintStripWidthTest`. Add to these, or a new
  pure class with its own test.
- There are no Compose tests of the guide, the notices or the failure cards. `TvShowRowFocusTest`
  shows how a Robolectric remote-key test is written; add one when the change is about focus.
- Then a device or emulator: a phone, and a TV at 1080p with D-pad keys only, in Classic and in
  Broadcast with Channel Preview. Where focus went: the AerioFocus log (live-tv-debugging skill).
- Before and after pictures in the PR, phone and TV, from a made-up playlist. No real lineup,
  server name or address in a picture.

## Known rough edges (2026-12-22)
Each was checked against the code on that date unless it says "seen on a TV". Remove a line when
it is fixed.
- Focus looks differ between surfaces: the guide cell is a flat 2 dp white border; settings rows a
  2 dp accent ring; `dpadFocusRing` on a filled button a white ring and 1.04 scale; `tvFocusScale`
  defaults to 1.08; the Show All Channels button is accent fill, 14 dp corners, 1.04.
- Two lines in `PlaylistViewModel.kt` still show an error's own message: the add and edit playlist
  forms ("Could not connect: ...", "Save failed: ...", from `loadFailureMessage`) and Refresh
  Session. The guide's and the list's lines go through `PlaylistErrorCopy`.
- The DVR lists and the recording details still format times with the locale's own short style
  instead of `ClockFormat` (`DvrMediaTabContent.kt`, `ProgramInfoTarget.kt`), so they can ignore
  the Time Format setting.
- Flag lettering still has three sizes (7.5 sp in a grid cell, 9 sp in the banner, the theme's
  labelSmall in lists and sheets); the chip shape is one (`EpgBadgeStyle`). Some feeds also put
  small raised "Live" or "New" letters in the title text itself; that is the feed's title, not a flag.
