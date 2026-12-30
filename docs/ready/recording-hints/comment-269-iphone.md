The two parts I had not seen on the iPhone yet, the Record button in the player and an M3U playlist, now tried too.

iPhone 18 Pro Max simulator, iOS 27.2, Xcode 27.3, `main` of the Apple app at 0b82d855 and the same with only this change. A made-up M3U playlist with a guide. One run of each, with three pictures of the player over 12 seconds:

| Where | `main` | With my change |
|---|---|---|
| Player controls | no Record button | A **Record** button above the progress bar |
| Top of the guide | nothing about recording | A **How to record** row, which opens a short list of the ways |

For an M3U playlist the list says that a future show can't be scheduled, and to record the show once it is on.

Player, `main` and with my change:

<img src="https://raw.githubusercontent.com/nreeb/AerioTV/e0fa7f7e69d484a04b0539f669867cb43538c2ab/evidence-record_hints/52816098908/iOS-parent-m3u-player-4s.png" width="240" alt="player on main"> <img src="https://raw.githubusercontent.com/nreeb/AerioTV/e0fa7f7e69d484a04b0539f669867cb43538c2ab/evidence-record_hints/52816098908/iOS-new-m3u-player-4s.png" width="240" alt="player with my change">

Guide, `main` and with my change, and the list it opens:

<img src="https://raw.githubusercontent.com/nreeb/AerioTV/e0fa7f7e69d484a04b0539f669867cb43538c2ab/evidence-record_hints/52816098908/iOS-parent-m3u-guide-45s.png" width="240" alt="guide on main"> <img src="https://raw.githubusercontent.com/nreeb/AerioTV/e0fa7f7e69d484a04b0539f669867cb43538c2ab/evidence-record_hints/52816098908/iOS-new-m3u-guide-45s.png" width="240" alt="guide with my change"> <img src="https://raw.githubusercontent.com/nreeb/AerioTV/e0fa7f7e69d484a04b0539f669867cb43538c2ab/evidence-record_hints/52816098908/iOS-new-m3u-list-30s.png" width="240" alt="the list it opens">

Not tried: tapping Record and making a recording, an iPad, a real iPhone, or an account that may not record.
