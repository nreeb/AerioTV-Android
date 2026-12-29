I built and tried this for the Apple TV app as well.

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

For the iPhone and iPad I have written the "How to record" row in the guide and a Record button in the player, but have not tried them yet.

Not tried: a real Apple TV, or an account that may not record.

I have the Apple change ready with tests if you want it.
