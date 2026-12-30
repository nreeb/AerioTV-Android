I tried this on a real Chromecast HD, and built and tried it for the Apple apps as well.

## Android, Chromecast HD

Android 14, `main` at 75b8ca52 and the same with only this change, a made-up Dispatcharr account that may record. One run of each:

| Where | `main` | With my change |
|---|---|---|
| Hint line in the guide | Hold Left Groups, Back Top channel | **Hold OK Record**, Hold Left Groups, Back Top channel |
| Empty DVR tab | Record a program from the guide or Live TV. | To record, hold OK on a channel or guide program and choose Record, or use the Record button in the player. |

![the guide with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d351963eeb86823345ab58b6ca8e66c3484f96fc/tv-test-6/hints/after-hints-1-guide.png)

## Apple TV and iPhone

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855. A made-up M3U playlist and a made-up Dispatcharr server. I opened the guide twice and the DVR tab once with each, on each version:

| Where | `main` | With my change |
|---|---|---|
| Hint line in the guide | Hold Left Earlier, Back Top channel | **Hold Select Record**, Hold Left Earlier, Back Top channel |
| Empty DVR tab, Dispatcharr account that may record | Recordings for the active playlist show up here. Schedule one from the guide. | To record, hold Select on a channel or guide program and choose Record, or use the Record button in the player. |
| Empty DVR tab, M3U | the same sentence | To record what is on now, hold Select on a channel or guide program and choose Record, or use the Record button in the player. |

On `main` an M3U user is told to schedule from the guide too, but an M3U playlist can only record what is on now.

Where Record is offered does not change, only the words.

Guide, `main`:

![main](https://raw.githubusercontent.com/nreeb/AerioTV/81daf696c062b8eb45dc1ed995e814fd5b089636/evidence-record_hints/52516671345/tvOS-parent-server-guide-again-30s.png)

Guide, with my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV/81daf696c062b8eb45dc1ed995e814fd5b089636/evidence-record_hints/52516671345/tvOS-new-server-guide-again-30s.png)

Empty DVR tab, with my change:

![the empty DVR tab](https://raw.githubusercontent.com/nreeb/AerioTV/81daf696c062b8eb45dc1ed995e814fd5b089636/evidence-record_hints/52516671345/tvOS-new-server-dvr-30s.png)

iPhone 18 Pro Max simulator, iOS 27.2, Xcode 27, the same two versions and made-up servers:

| Where | `main` | With my change |
|---|---|---|
| Top of the guide, Dispatcharr account that may record | nothing about recording | A **How to record** row, which opens a short list of the ways |
| Empty DVR tab, Dispatcharr account that may record | Recordings for the active playlist show up here. Schedule one from the guide. | To record, press and hold a channel or guide program and choose Record, or tap Record in the player. |
| Empty DVR tab, M3U | the same sentence | To record what is on now, press and hold a channel or guide program and choose Record, or tap Record in the player. |

<img src="https://raw.githubusercontent.com/nreeb/AerioTV/9de1199d95787eecd434d8210e45ca2f7bfd9e6e/evidence-record_hints/52672959194/iOS-parent-server-guide-45s.png" width="240" alt="main"> <img src="https://raw.githubusercontent.com/nreeb/AerioTV/9de1199d95787eecd434d8210e45ca2f7bfd9e6e/evidence-record_hints/52672959194/iOS-new-server-guide-45s.png" width="240" alt="with my change"> <img src="https://raw.githubusercontent.com/nreeb/AerioTV/9de1199d95787eecd434d8210e45ca2f7bfd9e6e/evidence-record_hints/52672959194/iOS-new-server-list-30s.png" width="240" alt="the list it opens">

It also puts a Record button in the iPhone player, which I have not seen in a picture yet.

Not tried: an iPad, a real Apple device, or an account that may not record.

I have the Apple change ready with tests if you want it.
