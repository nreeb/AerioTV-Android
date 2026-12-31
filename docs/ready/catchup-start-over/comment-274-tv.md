I have now tried this on a real TV as well.

Chromecast HD, Android 14, a made-up Dispatcharr server with catch-up, `main` at 75b8ca52 and the same with this change and the one for #275. I watched a program that was over for 100 s, closed it and opened its menu again:

| | `main` | With my change |
|---|---|---|
| Menu | Watch | Watch, **Play from Beginning** |
| Watch goes to | 106 s, where I had left | 106 s, where I had left |
| Play from Beginning goes to | not there | 0 s |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/startover/before-startover-8-over-beginning-1.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/startover/after-startover-8-over-beginning-1.png)

One run of Play from Beginning. Not tried: a real provider.
