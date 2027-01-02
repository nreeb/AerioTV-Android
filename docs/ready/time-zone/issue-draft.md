<!-- Logged by the fork owner as issue 294, 2027-01-01. The Chromecast result came after that and goes in a comment. -->
**Title:** [Feature]: Time Zone setting, so program times are right when the device's time zone rules are out of date

**App Version:** 0.5.15 (main at 75b8ca52)

**Device / Environment:** Chromecast with Google TV. Also Android TV and phone emulators, Android 14

**Detailed Description**

**Problem / use case:** On 2026-11-01 Manitoba, Alberta and British Columbia stopped changing their clocks. Winnipeg is now UTC-5 all
year, Edmonton UTC-6 and Vancouver UTC-7. A device learns that only from a system update. Without it, AerioTV shows every program there
an hour early: a game at 8:00 PM in Winnipeg is listed at 7:00 PM. My Chromecast does not offer Winnipeg in its list of time zones at
all, so it is set to another Central city, which really is an hour behind now.

**Proposed solution:** A Time Zone row under Time Format in Settings > Appearance:
- **Automatic** (the default) follows the device, as today. For the places above it uses the new rules when the device still has the old ones.
- **A city or a UTC offset picked by hand.** Each choice shows the time it is there now, so the right one is the one that matches the
  clock on the wall. The app's own rules are used for the cities that changed.

It is kept per device and does not sync, because a phone travels. Only what is shown changes: programs, catch-up and recordings are
still sent in UTC.

**Alternatives considered:** Waiting for a system update, which older TVs do not get. Choosing another city on the device, which works
until the clocks change there and changes every other app too. Using the location: it gives only the name of the zone, and the name is
not the problem.

**Additional context:** The next place that changes its clocks needs one line in the app. I have it ready with tests if you want it.

**Testing:** On a TV and a phone emulator with Android 14, which still has the old rules, set to Winnipeg: main shows an hour early, 3 of 3 starts
on each, and the change shows the right time, 3 of 3 on each. Set to Chicago, as my Chromecast is, picking Winnipeg puts the guide right at once and after 3 restarts.
Your unit tests and the new ones pass in both flavors. On my own Chromecast HD, with
the change in my own version of the app, the game that was listed at 7:00 PM is now listed at 8:00 PM. Not tried on a real phone.

**Apple and Roku:** From reading the code, both show times in the device's zone as well, so both are an hour early on a device with the old
rules. I have built the same setting for both, with the same choices and wording. Each would be its own pull request.
