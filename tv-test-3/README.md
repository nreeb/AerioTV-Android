# Very large library on a Chromecast HD (backlog bug 3), 2026-12-25

Part 3 of `docs/ready/tv-test-2.md`. Builds: run 51716624893, minified, from parent main 75b8ca52. Android 14. Test app
only, a made-up Dispatcharr over adb reverse with 133,200 movies in 12 groups of 11,100. The first load took 13 minutes.

Time from the tap on Group 03 to the app's own line `library published kind=movies n=11100`. Middle, lowest to highest.

| | Group 03 alone | Group 03 one second after All |
|---|---|---|
| Parent main, block 2 | 3.0 s (3.0 to 3.1), 5 times | **14.4 s** (14.3 to 14.4), 5 times |
| library-scan, block 2 | 3.1 s (3.0 to 3.3), 5 times | **2.4 s** (2.4 to 2.5), 5 times |
| library-scan, block 1 | 3.0 s (3.0 to 3.3), 10 times | **2.4 s** (2.4 to 2.5), 10 times |
| Parent main, block 1 (**not comparable**, see below) | 0.5 s (0.4 to 2.1), 10 times | 3.8 s (3.6 to 9.0), 10 times |

- **The fault shows on this TV, and the fix removes it.** While it waits, Group 03 is marked but Group 05's movies are
  still on screen (`parent-waiting.png`). `fix-shown.png` is Group 03 five seconds later with the fix.
- **Use block 2 for a before and after.** Both builds were opened afresh there. In block 1 the parent build was still open
  from loading the library minutes before. It was much faster, and from round 7 on two to four times slower. Cause not
  known.
- Even against that fast block the fix is quicker after All: 2.4 s against 3.6 s at best.
- A group picked by itself takes the same time on both builds, so the fix costs nothing there.

## Differences from the request
- Blocks of 10, 10, 5 and 5 (parent, fix, parent, fix), not four of five. The two kinds of change took turns in a block.
- Taps on the group, not the remote's OK key. The time starts when the tap command returns, as in `drive.py scan`.
- The first group change after opening Movies was not counted.
- Not tried: TV Shows, changing the sort, a real server.
- The installed AerioTV app was not touched. Every run: `timings.txt`. Movies have no artwork, so the tiles are empty.
