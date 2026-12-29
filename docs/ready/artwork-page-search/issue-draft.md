<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: The search for missing artwork reads the whole movie library again for every 1,000 titles

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Sony TV with Android 9; Android phone emulator, Android 14, with a test server and 133,200 movies

**Detailed Description**

With a TMDB key set and Program Posters on, the app looks through the library for titles that have no artwork, 1,000 at a time. For each 1,000 titles it reads and sorts the whole library again. With a big library on a slow TV that keeps the storage busy for a long time.

**Steps to reproduce:**

1. Add a playlist with a very large movie library.
2. Turn on Program Posters and enter a TMDB key.
3. Turn on Android's database timing: `adb shell setprop log.tag.SQLiteTime VERBOSE`
4. Restart the app and open Movies.
5. In the log, look for `SELECT id, artKey, title, year FROM vod_title`.

**Expected behavior:** Only the 1,000 titles that are needed are read.

**Actual behavior:** All titles are read and sorted each time.

**What I saw:** Time for the first 1,000 titles, on the emulator, over five starts of the app:

| | `main` | With my fix |
|---|---|---|
| Middle | 356 ms | 159 ms |
| Fastest to slowest | 310 to 548 ms | 78 to 414 ms |

On my Sony TV, with my own build and 127,510 movies, single searches took between 7 and 60 seconds. I have not measured that TV with the fix yet.

**Cause:** The query in `VodCatalogDao.artPage` asks for columns that are not in an index, so the database reads and sorts every row before it takes the first 1,000.

**The fix:** The 1,000 ids are picked from an index first, and only those rows are read.

**Apple app:** Not checked.

I have the change ready if you want it. My own version of the app has a test for it, but that needs a database test library this project does not use, so the test is not part of the change.
