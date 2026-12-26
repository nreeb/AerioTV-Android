**Title:** [Feature]: Keep All Channels in channel-number order when groups are sorted

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, M3U playlist from a made-up server

**Detailed Description**

**Problem / use case:** With the groups in Manual or A-Z order, All Channels lists the channels group by group. A group with channels 100 to 115 can come after one with channels above 13000. When I look for a channel by its number, it seems to be missing.

I moved my Sports group (channels 9 and up) above News (1 to 8) and started the app 3 times on each build:

| First channel of All Channels | `main` | With my change |
|---|---|---|
| Before the move | 1 | 1 |
| After the move | **9**, 3 of 3 | 1, 3 of 3 |

**Proposed solution:** All Channels follows the chosen channel sort. The group order only arranges the groups.

**Alternatives considered:** A setting for it, so that anyone who likes All Channels group by group can keep that.

**Additional context:** I know that the current order is on purpose, so I am asking first. I have this ready with tests if you want it.

`main`, the top of All Channels after the move:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/68d6330b68/docs/ready/all-channels-order/before.png)

With my change:

![with my change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/68d6330b68/docs/ready/all-channels-order/after.png)

**Apple app:** The same question applies there.
