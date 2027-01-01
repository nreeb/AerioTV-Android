I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test M3U playlist. The logo server refuses while the guide opens, and then works again. Three rounds on each, with the same result every time:

| Logos on screen | `main` | With my fix |
|---|---|---|
| Server good again for 100 seconds, guide left alone | No | Yes |
| After opening Settings and going back to Live TV | No | Yes |
| After starting the app again | Yes | Yes |

In those 100 seconds `main` asked for no logo again. With the fix it asked for all 7 on screen.

`main`, 100 seconds after the server was good again:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2d4e008c8c8f536c96f158003fde369acf735f3d/tv-test-7/logos/before-logos-1-2-server-good-100s.png)

With my fix (the test logo is a pink picture):

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2d4e008c8c8f536c96f158003fde369acf735f3d/tv-test-7/logos/after-logos-1-2-server-good-100s.png)

Not tried: a server that is slow and does not refuse.
