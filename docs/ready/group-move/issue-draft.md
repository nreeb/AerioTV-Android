<!-- ON HOLD, not to be logged: the numbers and the cause are being checked again, see README. -->
**Title:** [Bug]: On a TV, moving a group in Manage Groups hides it

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. In the TV guide, hold Left to open Groups, then open Manage Groups.
2. Choose Manual.
3. Hold OK on a group until it says Moving, and press Up once.
4. Press OK to put it down, as the text at the top says.

**Expected behavior:** The group stays On in its new place.

**Actual behavior:** The group turns Off when it is put down, and it is gone from Groups. All Channels also goes from the top of Groups to the bottom.

**What I saw:** On `main` the group was hidden in 3 of 3 moves. With my fix it was hidden in 0 of 3, and All Channels stayed at the top.

**Cause:** Pressing OK ends the move. Letting go of the same press is then read as a normal press, which switches the group Off.

**Logs / screenshots:**

After putting Sports down on `main`:

![Sports is Off](https://raw.githubusercontent.com/nreeb/AerioTV-Android/4498591a/docs/ready/group-move/before-put-down.png)

Groups afterwards, without Sports and with All Channels at the bottom:

![Sports is missing from Groups](https://raw.githubusercontent.com/nreeb/AerioTV-Android/4498591a/docs/ready/group-move/before-panel.png)

The same with the fix:

![Sports is still there](https://raw.githubusercontent.com/nreeb/AerioTV-Android/4498591a/docs/ready/group-move/after-panel.png)

**Not tried:** a real TV, and putting the group down with Back.

**Apple app:** From reading the code, Apple TV has a different fault in the same place: a group being moved can leave the screen. I have not run that yet.

I have a fix ready with tests if you want it.
