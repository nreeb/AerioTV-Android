<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: Moving through the guide keeps a slow TV busy for a long time after the server has read its guide again

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Sony TV with Android 9 and Dispatcharr; Android TV emulator, Android 16, with a test server and 699,000 stored programs

**Detailed Description**

When Dispatcharr reads a guide again, its programs get new numbers. As I move over a program in the guide, the app looks up its new number and saves it. Each save searches the whole stored guide. With a big guide on a slow TV the saves queue up, and the menu is slow until they are done.

**Steps to reproduce:**

1. Add a Dispatcharr playlist with many channels and let the guide load.
2. Set Live TV Layout to Channel Preview.
3. Refresh the guide source in Dispatcharr, so that its programs get new numbers.
4. Turn on Android's database timing: `adb shell setprop log.tag.SQLiteTime VERBOSE`
5. Before AerioTV refreshes its own guide, press Down through the channels.
6. In the log, look for `UPDATE epg_programme SET dispatcharrProgramId`.

**Expected behavior:** Saving a number takes no noticeable time.

**Actual behavior:** Every save reads the whole stored guide.

**What I saw:** Moving past 12 programs on the emulator:

| | `main` | With my fix |
|---|---|---|
| Saves | 12 | 12 |
| Time for all of them | 6.7 seconds | 1 ms |

On my Sony TV, with my own build, 16 of these saves ran one after another for 49 seconds, about 3 seconds each. I have not measured that TV with the fix yet.

**Cause:** `remapProgramId` in `EpgProgrammeDao` finds the row by the old program number, and no index holds that number.

**The fix:** The row is found by its channel and start time, which are indexed.

**Apple app:** Not checked.

I have the change ready if you want it. My own version of the app has a test for it, but that needs a database test library this project does not use, so the test is not part of the change.
