<!-- Draft for the parent's feature form. Not logged. Ask first: it adds an entry to Settings. The fork owner decides when. -->
**Title:** [Feature]: Search in Settings

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV

**Detailed Description**

**Problem / use case:** Settings has about 100 settings on a dozen pages. To change one you have to know which page it
is on, and on a TV every wrong page costs many presses of the remote.

**Proposed solution:** A search row at the top of Settings on a phone, and as the first entry in the list on a tablet
or TV. It finds settings by name and by common words for them, and opens the page the setting is on.

**Alternatives considered:** Regrouping the pages. That helps with some settings but moves things people already know.

**Additional context:** You asked for a feature request first on Apple pull request 145 and on 210 here. The list of settings is kept by hand, so each new setting needs one line. It opens the page and
does not scroll to the setting. I have it ready with tests if you want it.

**Testing:** On `main` with the change, phone and TV emulators: five searches each, all as expected, and the remote landed in the page for all 5 results on the TV. Not tried on a real device.

**Apple and Roku:** I have the same for both. Each would be its own pull request.

![Search in Settings on a phone](https://raw.githubusercontent.com/nreeb/AerioTV-Android/6eadeef1/docs/ready/settings-search/phone-search.png)
