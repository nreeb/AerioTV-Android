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

**Testing:** Phone and TV emulators with Android 14, a made-up Dispatcharr server, an account that is not an administrator, over two runs:

| | Phone | TV |
|---|---|---|
| Button, two streams with a notice and a third with the program | found it 6 of 6 | 4 of 4 |
| By itself, the same channel | found it 6 of 6, after about a minute | 3 of 3 |
| A notice on every stream | says so and returns to the channel | the same |
| By itself, a normal program for two minutes | left alone, 1 of 1 | 1 of 1 |

On the TV, three more presses do not count: the emulator's own setup window covered the app.

![The button on a TV](https://raw.githubusercontent.com/nreeb/AerioTV-Android/8d1b39ba/docs/ready/blackout-check/tv-button.png)

![The setting](https://raw.githubusercontent.com/nreeb/AerioTV-Android/8d1b39ba/docs/ready/blackout-check/tv-setting.png)

**Limits:** A second notice that looks different counts as a program, and another press goes on from there. A still picture that is not a notice can also start the automatic check. Each stream tried is one more connection to the provider. Not tried: a real notice or a real server.

The change is ready, with tests, if you want it.
