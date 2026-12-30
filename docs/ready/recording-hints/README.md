# Say on screen how to record (feature request)

Logged: [issue 269](https://github.com/jonzey231/AerioTV-Android/issues/269). Branch `ready/recording-hints`, on the fork, cut from the parent's main at 75b8ca52; the change is `change.patch`.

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
- Empty DVR tab: how to start, or that the account can't schedule recordings. The app shows the tab only once there is
  a recording and keeps it until it is closed, so this text appears after the last one is deleted, not to someone new.

**Tests.** 3 unit tests for the words, 1 for the hint strip. The parent's full
set with it: 1446 and 1443 tests (GitHub and Play build), 0 failed, 20 skipped in each (run 51722713984).

**Emulator.** Phone and TV steps are written (`drive.py hints`), on both builds, for a Dispatcharr account that may
record. The first run (51723985478) stopped on the parent's build, phone and TV, because there is no DVR tab without a
recording. It did show that the TV's hint strip there reads "Hold Left Groups, Back Top channel", with nothing on
recording. With one recording to start from (run 51779272108), the phone shows all of it: the "How to record" row, its list and
the empty DVR text (`phone-*.png`). The player step missed: the controls were not up when the picture was taken, on either
build, so the Record button there is not shown yet. 
TV, same run: the hint strip in the guide reads "Hold OK Record, Hold Left Groups, Back Top channel", before it had
nothing on recording (`tv-guide-before.png`, `tv-guide.png`), and the empty DVR tab says how to record
(`tv-dvr-empty.png`). It said "hold Select" there. Now it says "hold OK", as the rest of that tab does; that one word was
changed after the run. No crashes, one run per build. M3U, Xtream and an account that may not record are covered by the unit tests only. No real device tried.

**Other apps** (parent code read, 2026-12-25). The iPhone player already shows a Record button, for every channel that
has a stream, M3U and Xtream included. So the two apps differ there, and Android's own comment calls its rule "iOS
parity". Roku has "Record current program on server" in its player menu for accounts that may record. No text that says how to
record was found in the parent's Apple code (searched, not run), so Apple would need the same words. Roku's Program
Info has "Record on server", and its player shows what OK and Hold OK do; neither says where recording starts from the
guide. P139 and R29 still have to be compared with this.

**Repeated 2026-12-25, run 51784726238.** The phone shows the Record button in the player (`phone-player.png`); on the unchanged
build the controls were not up when the picture was taken, so there is no picture to compare. The TV shows the hint strip and the empty
DVR text again. The TV player step missed its controls on both builds. The unchanged build also crashed once while starting (issue 245).

**Apple TV, 2026-12-29** ([run 52516671345](https://github.com/nreeb/AerioTV/actions/runs/52516671345)). Apple branch `ready/recording-hints` on the Apple TV 4K
simulator, tvOS 26.5, with a made-up M3U playlist and a made-up Dispatcharr server. The guide's hint line starts with "Hold Select Record" 4 of 4 times and
has nothing on recording on the parent, 4 of 4. The empty DVR tab says how to record, with other words for M3U, which records only what is on now
(`apple-tv.txt`, text to post in `comment-269-apple.md`). 

**iPhone, 2026-12-30** ([run 52672959194](https://github.com/nreeb/AerioTV/actions/runs/52672959194) and [run 52816098908](https://github.com/nreeb/AerioTV/actions/runs/52816098908)).
iPhone 18 Pro Max simulator, iOS 27.2. The first run shows the How to record row, its list and the empty DVR text. The second has an M3U playlist: the row
and its list show there too, and the player has a Record button in 3 of 3 pictures, in none on the parent. The app kept running in all of them. Apple
EnhancedMain builds for the iPhone. Not tried: tapping Record and making a recording, and an iPad. Text to post for the second run: `comment-269-iphone.md`.
