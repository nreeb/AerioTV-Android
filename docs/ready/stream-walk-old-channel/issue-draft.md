<!-- Draft for the parent's bug form of the APPLE app. Not logged. -->
**Title:** [Bug]: Changing channel while the app looks for a working stream still switches the stream of the channel you left

**App Version:** 1.8.45 (main at 0b82d855)

**Device / Environment:** Apple TV 4K simulator, Xcode 26.6, made-up Dispatcharr server with two channels of three streams each

**Detailed Description**

**Steps to reproduce:**
1. Use a Dispatcharr playlist with an admin account.
2. Open a channel whose stream sends nothing. After about 28 seconds the app starts looking for a working stream.
3. Change to another channel while it asks the server which stream is playing. That takes up to 3 seconds.

**Expected behavior:** The search stops when I leave the channel.

**Actual behavior:** About a second after the new channel opens, the app tells the server to switch the stream of the channel I left. By then someone else may be watching that channel, and their stream would change too.

I ran it 3 times on each version. The made-up server takes 2 seconds to answer the question in step 3, and I changed channel during that time.

| Stream switched on the server | `main` | With my change |
|---|---|---|
| I stay on the channel (it should switch) | 3 of 3 | 3 of 3 |
| I change channel (it should not) | **3 of 3** | 0 of 3 |

**Logs / screenshots:** What the server was asked in one run on `main`:

```
 0.0 s  open channel 1
28.3 s  status of channel 1
29.5 s  open channel 2
30.4 s  change_stream for channel 1
```

With my change the last line does not happen.

**Testing:** Apple TV simulator only. Not tried: a real Apple TV, an iPhone, a real server, or a second person watching the channel.

**Android app:** From reading the code, it checks once more right before it asks for the switch, so it does not have this.

I have a small change ready for this if you want it.
