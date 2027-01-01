I tried this on a real Chromecast HD, and this fault does not happen there. So my fix is still only tested on the emulator.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. The same made-up channel: good sound, every video frame damaged. Three rounds of 150 s on each:

| | `main` | With my change |
|---|---|---|
| Stuck on "Reconnecting..." | 0 of 3 | 0 of 3 |
| "Channel Unavailable" with Retry | 0 of 3 | 0 of 3 |
| Times the channel was opened | 1 | 1 |
| The same channel undamaged | plays | plays |

On this TV the player's clock goes on as if the channel were playing. My guess is that its video chip hands out the damaged frames, where the emulator's decoder gives up. No message is shown for such a channel, with or without my change.

So the fault depends on the device, and I don't know which real devices have it.

Not tried: another real TV, a real channel, or a video format this TV cannot decode at all.
