I have now tried this on a real TV as well.

Chromecast HD, Android 14, a made-up Dispatcharr server, `main` at 75b8ca52 and the same with this change and the one for #274, in two runs:

| | `main` | With my change |
|---|---|---|
| Menu of a program that is on, channel with catch-up | Watch | Watch, **Watch from Start** |
| The same, channel without catch-up | Watch | Watch |
| Watch from Start asks for the program from | not there | its start, 11 of 11 |
| The server sends 20 s at a time | | goes on by itself each time |
| The server has nothing more | | asks three more times, a minute apart, then says "No more of this program is available yet" |

`main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/startover/before-startover-1-on-now.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/startover/after-startover-1-on-now.png)

One thing I noticed: each quick press of Right in the program asks the server anew.

Not tried: a real provider. I also did not get to see that skipping stops short of live on this TV: 30 presses of Right reached 15 minutes of a program that had been on for 36.
