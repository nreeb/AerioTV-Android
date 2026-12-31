I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test Dispatcharr server. I searched for a movie, opened it and pressed Back. Three rounds on each, with another movie each time:

| After Back | `main` | With my fix |
|---|---|---|
| The search is still there | 0 of 3 | 3 of 3 |
| What I see | All Movies | The search result |

`main`, after Back:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/30f8c098a53a455de1eada95636705fb6d3f3e80/tv-test-7/backsearch/before-backsearch-1-3-back.png)

With my fix:

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/30f8c098a53a455de1eada95636705fb6d3f3e80/tv-test-7/backsearch/after-backsearch-1-3-back.png)

Not tried: a search in TV Shows.
