# Say on screen how to record (feature request)

Not logged. Branch `ready/recording-hints`, local, cut from the parent's main at 75b8ca52; the change is `change.patch`.

**Why A204 was declined, and what is different.** It showed Record where the parent hides it on purpose. Read in the
parent's code:

| Playlist | Guide, channel list, Program Info | Player |
|---|---|---|
| Dispatcharr, account may record | Record | Record |
| Dispatcharr, account may not | hidden | hidden |
| M3U, Xtream | Record, for a program that is on now | hidden: the channel has no server id |

This version leaves every one of those as it is. The words name only what the playlist offers.

**What it adds.**
- Phone and tablet guide: a "How to record" row that opens a short list.
- TV: the hint strip starts with "Hold OK: Record", but not while the mini player needs the room.
- Phone player: a Record button where it was only in the menu.
- Empty DVR tab: how to start, or that the account can't schedule recordings.

**Tests.** 3 unit tests for the words, 1 for the hint strip. The parent's full
set with it: 1446 and 1443 tests (GitHub and Play build), 0 failed, 20 skipped in each (run 51722713984).

**Emulator.** Phone and TV steps are written (`drive.py hints`), on both builds, for a Dispatcharr account that may
record. Not run yet. M3U, Xtream and an account that may not record are covered by the unit tests only. No real device tried.

**Other apps** (parent code read, 2026-12-25). The iPhone player already shows a Record button, for every channel that
has a stream, M3U and Xtream included. So the two apps differ there, and Android's own comment calls its rule "iOS
parity". Roku has "Record current program on server" in its player menu for accounts that may record. No text that says how to
record was found in the parent's Apple code (searched, not run), so Apple would need the same words. Roku's Program
Info has "Record on server", and its player shows what OK and Hold OK do; neither says where recording starts from the
guide. P139 and R29 still have to be compared with this.
