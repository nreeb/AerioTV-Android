<!-- Draft for the parent's bug form. The fork owner logs it. -->
**Title:** [Bug]: A channel logo that fails to load once stays blank until the app is restarted

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Android TV emulator, Android 16, with a test M3U playlist

**Detailed Description**

If the server cannot deliver a channel logo at the moment the guide opens, the guide does not ask for it again. The logo stays blank even when the server is fine a few seconds later.

**Steps to reproduce:**

1. Let the server refuse the logos (error 503), and start the app without saved pictures.
2. Open the guide. The logos are blank, as expected.
3. Let the server deliver the logos again, 15 seconds later.
4. Leave the guide open for 100 seconds.
5. Go to Settings and back to Live TV.

**Expected behavior:** The logos appear once the server is fine again.

**Actual behavior:** They stay blank, also after step 5. They are there after the app is started again.

**What I saw:** Three rounds, the same each time:

| Logos on screen | `main` | With my fix |
|---|---|---|
| 100 seconds after the server is fine again | no | yes |
| After Settings and back | no | yes |
| After a new start of the app | yes | yes |

In those 100 seconds `main` asked the server for no logo at all.

**Cause:** `GuideLogoCache` in `GuideGrid.kt` keeps a failed logo as "no logo" and does not ask again.

**The fix:** A failed logo is asked for again after 15 seconds, then 1, 5 and 15 minutes, and only while its row is on screen.

**Not tried:** a real device.

**Apple app:** Not checked.

This may be related to closed issue #56, where logos were missing for channels made by Teamarr. I have not checked that.

I have the change ready, with tests, if you want it.

`main`, 100 seconds after the server is fine again:

![main](https://raw.githubusercontent.com/nreeb/AerioTV-Android/eecccc0cdcb2a39a4cf584aca7384dc577d8de93/docs/ready/guide-logo-retry/before.png)

With my fix (the test logo is a pink picture):

![with my fix](https://raw.githubusercontent.com/nreeb/AerioTV-Android/eecccc0cdcb2a39a4cf584aca7384dc577d8de93/docs/ready/guide-logo-retry/after.png)
