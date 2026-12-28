# Roku: every playlist failure says "timed out"

Bug 29. Branch `ready/playlist-error-reason` on the Roku fork, cut from the parent's `dev` a8a00f8, one commit with a test. Not logged.

**Cause, from the parent's code.** `M3uTask` sets its message to "Playlist download timed out." before it starts, and shows it for every answer that is not
200. So a wrong address (404) looks like a slow server.

| Server | Parent's `dev` (read) | With the fix (test) |
|---|---|---|
| 404, 410 | Playlist download timed out. | The playlist was not found on the server (HTTP 404). |
| 401, 403 | Playlist download timed out. | The playlist server refused access (HTTP 403). |
| Any other error | Playlist download timed out. | The playlist server did not send the playlist (HTTP 503). |
| Cannot be reached | Playlist download timed out. | Could not reach the playlist server. |
| No answer in 30 s | Playlist download timed out. | the same |

**The parent's checks pass on the branch, 2026-12-28:** all 188 test suites, the tool and package tests, the code check and the build.

The address is never shown. Test for a Roku: `../roku-guide-one-download/roku-test.md`.
