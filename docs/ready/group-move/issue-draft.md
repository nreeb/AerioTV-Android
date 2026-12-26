**Title:** [Bug]: On a TV, moving a group in Manage Groups hides it

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Steps to reproduce:**
1. In the TV guide, hold Left to open Groups, then open Manage Groups.
2. Choose Manual.
3. Hold OK on a group until it says Moving, and press Up once.
4. Press OK or Back to put it down, as the text at the top says.

**Expected behavior:** The group stays On in its new place.

**Actual behavior:** The group is often Off once it is put down, and gone from Groups. Holding OK often does not pick it up at all, and turns it Off instead. All Channels also goes from the top of Groups to the bottom.

**What I saw:** I moved four groups with OK held for about a second. Every group was On before its move.

| | `main` | With my fix |
|---|---|---|
| Holds of OK that picked the group up | **4 of 10** (4 others turned it Off) | 4 of 4 |
| Off after putting it down with OK | **2 of 2** | 0 of 2 |
| Off after putting it down with Back | **1 of 2** | 0 of 2 |

An earlier check with very short key presses hid the group in 3 of 3 moves, and 0 of 3 with the fix.

**Cause:** From reading the code, two things. While OK is held, every key repeat switches moving on or off again, so it depends on when you let go. And after OK puts the group down, letting go of that same press is read as a normal press, which switches the group Off.

**Logs / screenshots:**

After putting Sports down on `main`:

![Sports is Off](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2e08fd738e/docs/ready/group-move/before-put-down.png)

Groups afterwards, without Sports and with All Channels at the bottom:

![Sports is missing from Groups](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2e08fd738e/docs/ready/group-move/before-panel.png)

The same with the fix:

![Sports is still there](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2e08fd738e/docs/ready/group-move/after-panel.png)

**Not tried:** a real TV.

**Apple app:** From reading the code, Apple TV has a different fault in the same place: a group being moved can leave the screen. I have not run that yet.

I have a fix ready with tests if you want it.
