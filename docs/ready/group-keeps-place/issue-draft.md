<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: A group in Manual order loses its place when it has no channels for a while

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, with a test M3U playlist

**Detailed Description**

Some groups come and go, such as a sports league that only has channels on game days. In Manual order such a group should keep its place. It loses it as soon as I move any other group while it is away.

**Steps to reproduce:**

1. Set the group order to Manual and arrange the groups.
2. Refresh the playlist at a time when one group has no channels. It leaves the list, as expected.
3. Move another group up one place.
4. Refresh the playlist when the first group has channels again.

**Expected behavior:** The group is back where I had put it.

**Actual behavior:** It is at the very bottom, even below All Channels.

**What I saw:** Three rounds, each with another group:

| | `main` | With my fix |
|---|---|---|
| Hockey, AHL | Came back at the bottom | Behind News, as before |
| News | Came back at the bottom | Behind Films, as before |
| Hockey, NHL | Came back at the bottom | At the top, as before |

On this emulator a moved group was sometimes switched off as well, which is issue 270. I switched it on again each time.

**Cause:** Saving the order stores only the groups that are in the list at that moment (`setGroupOrder` in `AppPreferences`). The one that is away is no longer in the saved order, so it counts as a new group later.

**The fix:** Saving keeps the groups that are not in the list, each behind the group it followed before.

**Not tried:** a real device.

**Apple app:** From the code, it has the same fault. I have not built it there yet.

I have the change ready, with tests, if you want it.

`main`, Hockey, AHL is back:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/8a7a103d5e72354396eaceabdc4e11fb0e55135a/docs/ready/group-keeps-place/before.png)

With my fix:

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/8a7a103d5e72354396eaceabdc4e11fb0e55135a/docs/ready/group-keeps-place/after.png)
