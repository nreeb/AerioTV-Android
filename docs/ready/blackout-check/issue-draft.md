<!-- Draft for the parent's feature form, option A. Not logged. The fork owner decides whether and when. -->
**Title:** [Feature]: Find a working feed when a channel shows a blackout notice

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV, Dispatcharr playlist

**Detailed Description**

**Problem / use case:** A channel can have several streams. One may show "not available in your region" while another
has the game. The server sees a healthy stream, so nothing switches.

**Proposed solution:** A "Blackout detected" button in the player, for channels with two or more streams. It tries the
others and stops at the first with a different picture.

**Alternatives considered:** Switch Stream does this by hand. It is for administrators only and changes the channel for
everyone watching it.

**Additional context:** Before any code, one question. Dispatcharr can play a single stream of a channel at
`/proxy/ts/stream/<stream hash>`, for one viewer and without administrator rights. The app does not use that address
today. Would you be fine with it for this? If not, I will leave the idea.
