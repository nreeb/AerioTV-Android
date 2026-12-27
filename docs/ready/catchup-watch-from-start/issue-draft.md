**Title:** [Feature]: Watch a program that is still on from its start, on channels with catch-up

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, Dispatcharr playlist from a made-up server

**Detailed Description**

**Problem / use case:** If I turn on a show 20 minutes late, catch-up cannot help me until the show is over. Live Rewind only goes back to when I opened the channel.

**Proposed solution:** On a channel with catch-up, once a program has been on for two minutes, add "Watch from Start" under Watch in the guide and list menus. It asks for the same catch-up as for a program that is over.

**What I do not know:** whether every provider sends a program that is still on. I have not tried a real provider. Dispatcharr's code accepts it, and a comment there says some panels offer the whole length and others only what is written so far. So my version also handles a stream that ends early: it asks for the next part from there, and gives up with a message after three tries.

What I saw on the emulator:

| | `main` | With my change |
|---|---|---|
| Menu of a program that is on | Watch | Watch, Watch from Start |
| Starts at the beginning | not possible | 6 of 6 |
| Server sends 20 s at a time | not possible | went on by itself, 4 of 4 |
| Server never sends more | not possible | message after 201 s |

**Alternatives considered:** Offering it only after the first program that worked on that provider. It is safer, but harder to find.

**Additional context:** I know catch-up is limited to programs that are over on purpose, so I am asking first. I have this ready with tests if you want it. It builds on "Play from Beginning" for catch-up, which I am asking for separately.

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c476363aa2/docs/ready/catchup-watch-from-start/before.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/c476363aa2/docs/ready/catchup-watch-from-start/after.png)

**Apple app:** From reading its code, it has the same limit.
