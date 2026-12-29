# One sitting on a Roku

About 45 minutes. Needs a Roku in developer mode, a computer with Python on the same network, and the test kit (`server.py`, `nopicture.py`,
`clip.ts`). The kit's playlist, guide and channels are made up. Add the test playlist as a second connection; keep the real one.

Start `python3 server.py`. It prints three addresses: a page to open on the computer, a playlist and a guide. "Start counting again" on the page
sets the count to 0.

## Part 1, with the version that is on the Roku now (0.3.103-45, the old code for both faults)
1. Options, connections, "Add direct M3U and XMLTV connection". Playlist and guide address as printed.
2. Count to 0. Open the guide and start a watch. Write down: **seconds until programs show**, and **whole guide downloads after 1, 6 and 11 minutes**.
3. Change the playlist address to `/error/404.m3u`, then `/error/500.m3u`, on the same server. Write down the message each time. Put it back.

## Part 2, with the new version
4. Install the zip in the Roku's developer page. Settings stay.
5. Step 2 again. Expected: programs show, 1 download after 1, 6 and 11 minutes. If the first programs take much longer than before, say so.
6. Press right in the guide to 24 hours ahead. Programs keep coming; the count goes up by about 2.
7. "Refresh guide" in the options menu: 1 more download at once.
8. Step 3 again. Expected: "not found on the server (HTTP 404)" and "did not send the playlist (HTTP 500)".

## Part 3, faults known from Android (new version, any order, a photo of each last screen helps)
9. Channel 2, "Cut, then silent": after 30 s the server cuts it. Expected by reading: "Reconnecting once", then after about 25 s a message with Retry.
   Retry should bring the picture back. Write down the seconds.
10. Channel 3, "Goes quiet, then silent": the same, starting about 20 s later.
11. Channel 4, "Sound, broken picture": watch for 90 s. Is there a message, or black with sound for good? Not known by reading.
12. Channel 5, "Cut, then good": the picture is back by itself.
13. On channel 1 press Home during playback. The page says "closed by the Roku" within a few seconds.

## Part 4, a quick look at what is offered to the Roku parent (new version, the real playlist)
One look at each; "fine" or what was wrong.
- 28, 36: the guide loads, and a channel with "&" in its guide id has programs.
- 29: Options in the guide has "Record this program".
- 30, 40: Guide style Broadcast and Classic; the now line goes behind the titles.
- 31: Settings has Recommended Settings and Search Settings.
- 32: a media server title opens and plays.
- 33: Manage groups, move a group; it stays selected.
- 35: a movie plays, and jumps ahead and back.
- 37: set a reminder on a program.
- 38: Movies, options menu, "Recommended for You".
- 39: Back in the guide goes to the first channel, then to the top menu.
