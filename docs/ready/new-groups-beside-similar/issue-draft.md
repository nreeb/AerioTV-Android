<!-- Draft for the parent's feature form. The fork owner logs it, after the bug about a group that loses its place (bug 40). -->
**Title:** [Feature]: In Manual group order, place a new group next to similar ones

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 14, with a test M3U playlist

**Detailed Description**

**Problem / use case:** My sports groups are made each day, one for each league with games, with names like "Hockey | NHL" and "Hockey | AHL". In Manual order a group I have never had before goes to the bottom, far away from the other hockey groups, where I miss it.

**Proposed solution:** An option in Manage Groups, shown only while the order is Manual: New Groups Next to Similar Ones. When it is on, a new group goes behind the last group whose name begins the same way, up to the first "|" or ":". A group with a plain name still goes to the bottom. It is off unless someone turns it on, and it syncs with the group order.

**Alternatives considered:** A-Z order keeps the names together, but then I cannot put my favorite groups first. Doing this without an option would surprise people who look for new groups at the bottom.

**Additional context:** I have this ready with tests if you want it. It builds on the fix for the bug where a group in Manual order loses its place.

**Testing:** I refreshed a playlist that had a new group, "Hockey | WHL":

| Option | Where the new group is |
|---|---|
| Off | At the bottom, as today |
| On | Behind "Hockey \| AHL", the last hockey group |

It stayed that way after a restart, and turning the option off and on moved it each time. I have not tried it on a real device.

**Apple app:** Not built there yet. I would do it if you want this.

With the option on:

![with the option on](https://raw.githubusercontent.com/nreeb/AerioTV-Android/8a7a103d5e72354396eaceabdc4e11fb0e55135a/docs/ready/new-groups-beside-similar/after.png)
