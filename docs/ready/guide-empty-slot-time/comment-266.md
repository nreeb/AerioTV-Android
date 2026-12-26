<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/266 -->
The channel list on a phone has this too. Phone emulator, Android 14, a channel without a guide, once on each build:

| | `main` at 75b8ca52 | With my fix |
|---|---|---|
| Time left on its row | **23h 59m** | none |
| Record from Now | **24 hours**, 3:50 PM to 3:50 PM | one hour |

`main`, the list and the Record page:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d15df032fc/docs/ready/guide-empty-slot-time/before-list.png)

With the fix:

![with the fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/d15df032fc/docs/ready/guide-empty-slot-time/after-list.png)

From reading the code, Favorites, the cast card and Radio Mode take the same slot. The fix covers them, but I have not run those.
