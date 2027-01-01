**Apple TV: I built it for the normal player after all, and it works on the simulator**

I wrote here that Apple would be a bigger job, because its normal player has no setting for a sound delay. The app can move the sound itself while it prepares the live stream, so I tried that. Each channel keeps its own value, in steps of 100 ms up to 3 seconds either way, and it is in the Options menu on Apple TV too.

Apple TV simulator (tvOS 26.5), the current Apple code (1.8.45) with only this change, test channels with a flash and a beep every 10 seconds. I measured the time between the two in a recording:

| Test | Sound compared with the picture |
|---|---|
| A channel whose sound is 1 second early | 1 second early |
| After ten presses of "Audio later +100 ms" | In sync, 2 of 2 |
| The same channel after closing and opening the app | In sync, 2 of 2 |
| Another channel | Not touched, 2 of 2 |
| A channel in sync, set to -200 ms | 200 ms early, 6 of 6 |
| Set to -3000 ms | 3 seconds early, 6 of 6 |
| Set to +3000 ms | 3 seconds late, 2 of 2 |
| Changed while rewound | Right, and it stays at the same place, 4 of 4 |

It opens every channel once. Nothing more is asked of the server when the sound is moved.

The menu at 0 ms:

![the menu at 0 ms](https://raw.githubusercontent.com/nreeb/AerioTV/450a1d3768a8e7e14e1151c52c411610089fd83a/evidence-sync_tv/53037403265/tvOS-new-early-pressed-round1-2-options.png)

After ten presses:

![the menu after ten presses](https://raw.githubusercontent.com/nreeb/AerioTV/450a1d3768a8e7e14e1151c52c411610089fd83a/evidence-sync_tv/53037403265/tvOS-new-early-pressed-round1-3-after-presses.png)

**What it costs:** a channel with a value opens later, because the app has to wait for the sound or picture that belongs to it: about 2 seconds more at 200 ms and about 4 at 1 to 3 seconds. Channels at 0 are as quick as before.

The picture sometimes stood still for 2 to 3 seconds soon after a channel opened. That happened with the sound moved earlier (3 of 12 plays) and also at 0 (3 of 16), so I do not think it comes from this change.

Not tried: a real Apple TV, an iPhone and a real channel. Not covered: live channels that are already HLS, movies, recordings and AirPlay.

The branch for Apple is ready if you want it: https://github.com/nreeb/AerioTV/tree/ready/audio-sync-per-channel
