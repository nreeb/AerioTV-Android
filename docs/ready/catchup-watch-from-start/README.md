# Watch from Start for a program that is still on

Feature 11. Branch `ready/catchup-watch-from-start` on the fork, on top of `ready/catchup-start-over`. The fork owner asked for it on 2026-12-26. Not logged.

**Today, by reading the parent's code:** catch-up is offered only once a program is over (`canReplay`), because panels report no archive for one that is on.
Live Rewind goes back only to when the channel was opened.

**The change:** on a channel with catch-up, two minutes into a program, the menus in the guide and in the list have "Watch from Start" after Watch. A seek
stops a minute short of live. If the stream ends in the middle of the program, the player says "Waiting for more of this program", asks again from there when
there is more, and gives up with a message after three tries a minute apart that bring nothing new (`AiringCatchup`, `CatchupNextPart`).

**What servers do, and what is not known**
- Dispatcharr, by reading its code (main and dev, 2026-12-26): a session takes any start time and does not refuse a program that is on. A comment in its
  `timeshift/views.py` says that for such a program some panels advertise the full length, and others only what is written so far.
- So whether it works depends on the provider behind it. **No real provider was tried.** If one refuses, the usual catch-up error card comes.
- That an archive runs a minute behind live is a guess.
- It always starts at the beginning. While the program is on, no button goes back to a saved position.
- A phone's mini player does not ask for the next part. It stops there, keeps the place, and goes on when it is opened again.
- On an Xtream Codes playlist a start has whole minutes only, so going on after such an end repeats up to a minute.

**Checks:** the parent's full unit tests and the TV emulator with a made-up server, queued 2026-12-26 (item `startover`).

**Apple:** by reading, the same rule: only a program that is over. Not built. **Roku:** not checked.
