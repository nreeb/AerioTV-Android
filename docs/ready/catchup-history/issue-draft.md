<!-- Draft for the parent's feature form. Not logged. For open pull request 226, which has no issue. Covers feature 2. -->
**Title:** [Feature]: Choose how much past guide to keep, and see what Guide Days needs

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android phone and Android TV, Dispatcharr playlist

**Detailed Description**

**Problem / use case:** Channels with catch-up keep their past guide on the device, up to 30 days. With thousands of channels that can take a large part of a small TV's free space, and nothing in the app says how much. Guide Days is the only limit, and it sets the past and the coming days together, so keeping less history also means a shorter guide ahead.

**Proposed solution:** A Catch-up History setting with 1, 3, 7 or 14 days, or All, which stays the default. Guide Days shows about how much room each choice needs and how much is free, measured from the guide already on the device.

**Alternatives considered:** A fixed lower limit. That would take away catch-up that some people use.

**Additional context:** The size shown is an estimate. With a shorter history, older programs can no longer be started from the guide. You asked for a feature request first on Apple pull request 163, which has the same.

**Testing:** Unit tests only for the setting and the estimates. The part of 226 that removes made-up programs is reported separately in issue 252.

I opened pull request 226 for this before I knew that you want an issue first. It also held other changes, so I am closing it. Two smaller versions are ready if you want this, one for the setting and one for the sizes.
