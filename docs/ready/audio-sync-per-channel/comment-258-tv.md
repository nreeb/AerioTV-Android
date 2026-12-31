I have now tried this version on a real TV, with the remote.

Chromecast HD, Android 14, `main` at 75b8ca52 and the same with only this change, a made-up server on the same network. A channel that reports no audio tracks, one run of each:

| With the TV remote | `main` | With my change |
|---|---|---|
| Down from the slider | stays on the slider | reaches +100 ms |
| Right four times on the slider | stays at 0 ms | +200 ms |
| +100 ms thirteen times after that | cannot be reached | +1500 ms |
| After a restart, on that channel | 0 ms | +1500 ms |
| After a restart, on another channel | 0 ms | 0 ms |

So on `main` the remote could not change Audio Sync at all on this channel.

`main`, after pressing Down, no button has the focus:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/sync/before-sync-2-after-down.png)

With my change, at +1500 ms:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/e2e29359dcccaeb94420357bded6833b47dc132e/tv-test-6/sync/after-sync-4-after-button.png)

The black area over the video is only in the screenshots, the TV itself looks normal.

Not tried: a channel with several audio tracks. The made-up channel has no sound, so I did not check here that the sound moves.
