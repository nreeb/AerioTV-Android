# late (issue 272): stopped part way, not a result yet

Stopped by the owner on 2026-12-27 at about 10:58, to go on in a few days. Only the parent build was tried;
its last check (a feed that cannot be decoded) and the whole fixed build are missing. **Run this item again from the start.**

| Parent build | First bytes after | Picture after | Player rebuilt |
|---|---|---|---|
| server silent for 20 s, 5 times | 21.0 to 22.2 s | 21.6 to 27.1 s | never |
| no wait, 3 times | 1.7, 1.9, 7.6 s | 2.2, 4.4, 8.3 s | never |

- **The parent did not rebuild the player in any of the five silent starts.** Its log shows a silent-start budget of
  28 s ("learned none, first attempt"), longer than the 20 s wait. Check this against the claim in issue 272.
- The laptop reached the TV over a slow link (ping 0.3 to 0.8 s), and the video went over it too. Four of the five
  long checks had stalls, some with "Reconnecting". Do not read those stalls as app faults.
- All eight playback pictures are partly or fully black, also without a wait. The cause is not known: it may be the
  screenshot, the made-up video or the decoding. Nobody looked at the TV itself.
