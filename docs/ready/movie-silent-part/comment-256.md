<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/256 -->
The report above rests on one run on `main`, so I ran it three times on each version, on a TV emulator with Android 14. The made-up server accepts requests for second 60 to 75 of the movie and never answers them.

| | `main` | With my fix |
|---|---|---|
| Freezes at 1:00 | 3 of 3 | 3 of 3 |
| After that | "Playback Problem" after 106 to 107 s. It was still there 230 s after the start, and every new try asked for the same spot | The movie goes on after about 16 s, 3 of 3 |

With the fix about 30 s of the movie are skipped.

`main`, 170 s after the start:

![Playback Problem on main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/cb78bc30c32e6bd98d54751e7568cf75a9204a46/docs/ready/movie-silent-part/before-170s.png)

With the fix, at the same moment the movie plays:

![the movie plays](https://raw.githubusercontent.com/nreeb/AerioTV-Android/cb78bc30c32e6bd98d54751e7568cf75a9204a46/docs/ready/movie-silent-part/after-170s.png)

Not tried: a real TV with this fix alone, or a real server that does this.
