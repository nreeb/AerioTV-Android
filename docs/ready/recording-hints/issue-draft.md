<!-- Draft for the parent's feature form. Not logged. Mention PR 204: this is the smaller version. -->
**Title:** [Feature]: Show how to record

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV

**Detailed Description**

**Problem / use case:** Recording starts by holding a program or a channel, and nothing on screen says so. On a phone the
player has Record only inside a menu.

**Proposed solution:** A "How to record" row in the phone and tablet guide, "Hold OK: Record" at the start of the TV's
hint strip, a Record button in the phone player, and a line on the DVR tab when it is empty.

**Alternatives considered:** My pull request 204, which you declined because it showed Record where the app hides it on
purpose. This leaves Record exactly where it is.

**Additional context:** One question: on M3U and Xtream playlists the guide offers Record for a program that is on now,
but the player does not, while the iPhone player does. Is that on purpose? I left it alone. I have this ready with tests if you want it.

**Testing:** Phone and TV emulators, once each: the "How to record" row and its list, the TV hint strip and the DVR text all show. The Record button in the phone player is not checked on screen yet. Not tried on a real device.

**Apple and Roku:** Both would need the same words. I have a version for each.

![The list on a phone](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6eadeef1/docs/ready/recording-hints/phone-how-to-record.png)

![The hint strip on a TV](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6eadeef1/docs/ready/recording-hints/tv-guide.png)
