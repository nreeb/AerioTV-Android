<!-- Draft for the parent's feature form. Not logged. Ask first: it adds a page to Settings. The fork owner decides when. -->
**Title:** [Feature]: Suggest settings that fit the device

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV

**Detailed Description**

**Problem / use case:** The right value for Match Frame Rate, Startup Refresh Rate, Surround Sound Passthrough, Buffer
Size, Request Timeout and Max Retries depends on the screen, sound output, memory and network of one device. The app
can read those, but most people do not know what theirs reports.

**Proposed solution:** A page that compares these six settings with what the device reports. It lists only those it
would change, with the current value, the suggested value and the reason. Each has a switch, and nothing changes until
Apply. If the device does not report something, nothing is suggested for it.

**Alternatives considered:** Changing the defaults, or setting them automatically. Both would change settings people did
not ask to change.

**Additional context:** The limits, such as what counts as weak Wi-Fi, are my judgment and easy to change. I have not
measured how much each suggestion helps. I have it ready with tests if you want it.
