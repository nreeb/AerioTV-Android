<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/258 -->
A correction to the small fault above: I wrote that the 100 ms buttons work with a TV remote. On a channel that reports no audio tracks they cannot even be reached. The slider has the focus and takes Up and Down as a change of its value, so the remote cannot leave it, and its own step of 20 ms is rounded away.

I ran the same steps once on each version, on a TV emulator with Android 14:

| With a TV remote | `main` | With my change |
|---|---|---|
| Down from the slider, to +100 ms | never leaves the slider | reaches the button |
| Right four times on the slider | stays at 0 ms | +200 ms |
| +100 ms thirteen times after that | not possible with the remote | +1500 ms |
| After a restart, on that channel | 0 ms | +1500 ms |
| After a restart, on another channel | 0 ms | 0 ms |

On `main` I set +100 ms by touch instead, and it was gone after the restart.

`main`, after pressing Down, no button has the focus:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/7cd0dc3939b6f5790daebc2548c8fdf65150e0c9/docs/ready/audio-sync-per-channel/before-down.png)

With my change, after pressing Down:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/7cd0dc3939b6f5790daebc2548c8fdf65150e0c9/docs/ready/audio-sync-per-channel/after-down.png)

My first version had the same trap. The change uses the app's own `dpadFocusEscape`, which the Settings sliders have already. I can send that fix alone.

Not tried: a channel with several audio tracks in this run, or this version on a real TV.
