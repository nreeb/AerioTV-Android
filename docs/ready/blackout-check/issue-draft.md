<!-- Draft for the parent's feature form. Not logged. The fork owner decides whether and when. -->
**Title:** [Feature]: Find a working feed when a channel shows a blackout notice

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV, Dispatcharr playlist

**Detailed Description**

**Problem / use case:** A channel can have several streams. One may show "not available in your region" while another
has the game. The server sees a healthy stream, so nothing switches.

**Proposed solution:** A "Blackout detected" button in the player menu, for channels with two or more streams. It tries
the others and stops at the first with a different picture. A setting, off by default, does the same
by itself when the picture stands still for a while. It then only switches to a stream whose picture moves.

**Alternatives considered:** Switch Stream does this by hand. It is for administrators only and changes the channel for
everyone watching it.

**Additional context:** You had two concerns about this before.

- The text recognition library is gone. The app only compares pictures.
- It still plays a single stream at `/proxy/ts/stream/<stream hash>`, which the app does not use today. That is what
  makes it work without administrator rights and without switching other viewers. Would you be fine with it for this?

The change is ready, with tests, if you want it.
