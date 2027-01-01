I have now tried this on a real TV with programs that move, and it works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only this change, with a test M3U playlist and guide. I set a reminder on four shows at 6:00 PM and refreshed with a new guide:

| Show in the new guide | `main` | With the change |
|---|---|---|
| 30 minutes later | Reminder is not on it | Reminder moved with it |
| 30 minutes earlier | Reminder is not on it | Reminder moved with it |
| 2 hours later | Reminder is not on it | Left alone, as described above |
| Not moved | Reminder is still on it | Reminder is still on it |

The alerts move too. On `main` the TV still had only the old one, at 5:55 PM. With the change it had 5:25, 5:55 and 6:25 PM.

`main`, the show that is now 30 minutes later offers Set Reminder:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2de0f6f1eec0589c4918e4986330d7111c563bd5/tv-test-7/moved/before-moved-2-menu-1.png)

With the change it offers Cancel Reminder:

![with the change](https://raw.githubusercontent.com/nreeb/AerioTV-Android/2de0f6f1eec0589c4918e4986330d7111c563bd5/tv-test-7/moved/after-moved-2-menu-1.png)

Not tried: waiting for the alert to appear, and a real provider's guide.
