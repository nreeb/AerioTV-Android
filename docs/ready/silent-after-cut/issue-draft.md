<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: A channel that is cut off waits 50 seconds on a connection that sends nothing

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. Play a live channel.
2. Let the server end the connection, accept the next one and send nothing on it. A connection after that would have video at once.

**Expected behavior:** The app gives up on the silent connection soon and asks again.

**Actual behavior:** It waits about 50 seconds on the silent connection. That is the limit for opening a channel, where a server may still be looking for a source.

**Logs / screenshots:** Seconds from the cut until the picture is back:

| After the cut | `main` | With my fix |
|---|---|---|
| Connection ended, the next one is silent, 3 times | 60 to 62 | 33 to 34 |
| The server goes quiet, the next connection is silent, 3 times | 84 to 92 | 55 to 65 |
| Dispatcharr address, the next one is silent, 2 times | 60 to 61 | 46 to 47 |

`main`, 50 seconds after the cut:

![no picture on main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6bc5ba34e9acd5326f8d0d7a6c39ec8724f061ee/docs/ready/silent-after-cut/before-50s.png)

With my fix, at the same moment:

![the channel plays](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6bc5ba34e9acd5326f8d0d7a6c39ec8724f061ee/docs/ready/silent-after-cut/after-50s.png)

**The fix:** Only the first connection after a cut gets a shorter limit: 28 seconds, or 42 on a Dispatcharr address, because that server can be silent for 20 to 40 seconds while it changes the source. A channel that is known to start slowly gets longer. The app closes the old connection before it opens a new one.

**What it costs:** A server that is not Dispatcharr and needs 40 seconds after a cut is asked to start over once. Its picture then came after about 70 seconds and not 41, 2 of 2 times. A server that needs 20 seconds, and a Dispatcharr address that needs 40, were left alone.

**Testing:** On the emulator as above. Not tried: a real TV, or a real Dispatcharr server.

**Apple app:** I have not checked it yet.

I have a change ready with tests if you want it.
