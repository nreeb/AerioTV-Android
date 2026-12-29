<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/271 -->
The Apple TV app has this fault in another form: the screen stays black and nothing is said at all, not even "Reconnecting".

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, `main` of the Apple app at 0b82d855. The same made-up kind of channel: good sound, every video frame damaged. Three rounds on each version:

| | `main` | With my change |
|---|---|---|
| Black, with no message and no Retry | **3 of 3**, for all 120 s | 0 of 3 |
| "Unable to Play" with Retry | 0 of 3 | 3 of 3, after 55 to 57 s |
| Times the channel was opened | 1 | 3, one after another |
| A healthy channel is left alone | not tried | 3 of 3, opened once |
| A channel that is cut and comes back plays on | not tried | 3 of 3, no message |

**Cause:** The app takes a video with a size and a moving clock for one that is playing. A damaged video has both.

**What my change does:** It asks the screen layer whether a picture is really there. After 8 s of playing without one it starts the channel again, twice at most, and then shows the message. Each time the old connection is closed first. It does not go on trying by itself after that.

`main`, after 120 s:

![black](https://raw.githubusercontent.com/nreeb/AerioTV/c532a5ad06b140626b05ab29870937580dc9c1fa/evidence-black_picture/52419660913/tvOS-parent-round1-channel3-120s.png)

With my change, after 60 s:

![Unable to Play, with Retry](https://raw.githubusercontent.com/nreeb/AerioTV/c532a5ad06b140626b05ab29870937580dc9c1fa/evidence-black_picture/52419660913/tvOS-fix-round1-channel3-060s.png)

**Not tried:** a real Apple TV, a real channel, an iPhone, Multiview, or the Retry button. I did not check whether the sound could be heard. How often a real channel does this is not known.

I have the Apple change ready with tests if you want it.
