<!-- Draft for the parent's feature form. Not logged. For open pull request 218, which has no issue. Covers feature 3. -->
**Title:** [Feature]: Remember Audio Sync for each channel, with a wider range

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV

**Detailed Description**

**Problem / use case:** Some channels send their sound early or late. Audio Sync corrects it, but the value goes for every channel and is gone after the app restarts, so it has to be set again each time. It stops at 1000 ms, and one of my channels needs more.

**Proposed solution:** Live TV keeps one value for each channel, saved on the device. The range becomes 3000 ms either way. Movies, episodes and recordings keep today's behavior.

**Alternatives considered:** One saved value for all channels. That would put the sound off on every channel that is fine.

**Additional context:** There is also a small fault: on a TV remote, Left and Right do not move the slider, only the 100 ms buttons work. One press moves it 20 ms, and that is rounded back to the nearest 50. I can send that fix alone.

**Testing:** On a TV emulator with the change, the value was saved for its channel and still there after a restart. On a Chromecast HD, a change of one second moved the sound by one second against the picture.

**Apple app:** It has the same 1000 ms limit and forgets the value too. It is not built there yet, and I would do it if you want this.

I opened pull request 218 for this before I knew that you want an issue first. I am closing it for now, and can open it again if you want this.
