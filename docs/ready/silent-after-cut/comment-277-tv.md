I have now tried this on a real TV. It has the same fault there, and the fix shortens the wait.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. Seconds from the cut until the picture is back:

| After the cut | `main` | With my fix |
|---|---|---|
| Connection ended, the next one is silent, 3 times | 59.8 to 60.6 | 32.9 to 33.1 |
| The server goes quiet, the next connection is silent, 3 times | 81.0 to 82.2 | 53.9 to 54.3 |
| Dispatcharr address, the next one is silent, 2 times | 60.1 and 61.0 | 46.7 and 47.2 |
| Connection ended, the next one is good, once | 4.3 | 4.3 |
| Server needs 20 s after the cut, once | 24.1 | 24.9 |
| **Server needs 40 s after the cut, once** | **44.2** | **73.4** |
| The same with a Dispatcharr address, once | 44.5 | 45.1 |

The price is the same as on the emulator: a server that is not Dispatcharr and needs 40 s is asked to start over once.

`main`, 50 seconds after the cut:

![still reconnecting](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/cutoff/before-cutoff-closed-then-silent-1-50s.png)

With my fix, at the same moment:

![the channel plays](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/cutoff/after-cutoff-closed-then-silent-1-50s.png)

Not tried: a real server.
