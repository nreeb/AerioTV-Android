# Watch from Start for a program that is still on

Feature 11. Branch `ready/catchup-watch-from-start` on the fork, on top of `ready/catchup-start-over`. The fork owner asked for it on 2026-12-26. Logged: [issue 275](https://github.com/jonzey231/AerioTV-Android/issues/275).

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

**Checks:** the parent's full unit tests pass, both flavors (run 52012625644). TV emulator, Android 14, made-up Dispatcharr, 2026-12-27 (run 52029396530,
item `startover`; `before.txt`, `after.txt`):
- The menu of a program on for 5 to 20 minutes has "Watch from Start" on the channel with catch-up, 7 of 7 times, not on the one without (once). Parent main: not there.
- It asked the server for second 0 of the program, 6 of 6 times.
- A server that sends 20 s at a time: went on by itself at 20, 40, 60 and 80 s, 4 of 4, about 1 to 2 s after each end.
- A server that has 20 s and next to nothing after: asked again three times a minute apart, then said "No more of this program is available yet" after 201 s, and asked no more.
- **Not shown:** that skipping stops short of live. 30 presses of Right only got to 446 s of a program on for 21 minutes; the rule has a unit test. Quick presses
  did not always add up there. That is how seeking in catch-up with sessions works on parent main too, by reading.
- Not tried: a phone, the list's menu, Xtream Codes, a real provider. The build with the change crashed twice while starting, the known crash (issue 245).

**Apple:** by reading, the same rule: only a program that is over. `ready/catchup-watch-from-start` on the Apple fork (2026-12-29) has the same rules, times and words. Apple TV 4K simulator, tvOS 26.5, 2026-12-30 ([run 52631737713](https://github.com/nreeb/AerioTV/actions/runs/52631737713)), one round:
- The menu of the program that is on has "Watch from Start", on the parent's code not. It opened at 0 s, and skipping forward stopped at 6:15 when live was at about 7:18.
- The server ends the stream where its recording ends: the app showed the waiting text and went on by itself, from 381, 472 and 564 s.
- A recording that stopped after 60 s: asked again three times a minute apart, then "No more of this program is available yet". Never two connections at once.
- A first run (52586447331) showed the menu and the start too, then the simulator went black and stopped answering. The cause is not known. The second run started the simulator afresh for each part.

Numbers: `apple-tv.txt`. Text to post: `comment-275-apple.md`. Not tried: an iPhone, a real Apple TV, a real provider, going back after the last message. **Roku:** not checked.
