<!-- Draft for the parent's bug form. Not logged. Wait for the answer on pull request 226. The fork owner decides when. -->
**Title:** [Bug]: Made-up programs are stored for channels without a guide, and fill the database

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Phone emulator, Android 14 (API 34), made-up Dispatcharr server with 3,000 channels, 2,000 of
them without a guide.

**Detailed Description**

Dispatcharr's guide grid makes up six four-hour programs a day for every channel without a guide, named after the
channel. The app stores all of them for every day it loads.

**Steps to reproduce:**
1. Add a Dispatcharr playlist with many channels that have no guide assigned.
2. Let the guide load, then open the app once more.
3. Count the rows in `epg_programme` that last four hours and have no program id.

**Expected behavior:** Only real programs are stored.

**Actual behavior:** 264,000 made-up programs, about 100 MB of the database.

**A possible fix:** Skip programs whose id starts with `dummy-standard-`, and remove the stored ones once, in small
steps. With that 0 were stored on a new install, and an update removed all 264,000 in 4 minutes in the background. The
user's own dummy guide sources (`dummy-custom-`) are left alone.

I have it ready with tests if you want it. Not tried on a TV, a physical phone or a real server.
