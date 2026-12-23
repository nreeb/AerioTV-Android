# Evidence for upstream issues and pull requests

Screenshots and logs that back the rows in `docs/upstream-ledger.md` on EnhancedMain. One folder per ledger item. Fork only; never part of a branch offered to a parent.

## reminders-follow-moved (parent issue 237)
Phone emulator (Pixel 8, API 36), 2026-12-23, branch `ready/reminders-follow-moved`, test M3U and XMLTV with made-up channels.
- 01: reminder set on Moving Show at 2:30 PM. Alarm at 14:25.
- 02: the guide moved it to 3:00 PM; after a refresh the reminder is on the new slot (Cancel Reminder). Alarm at 14:55. Log: `[REMINDER] 1 reminder(s) followed their program to a new time`.
- Not pictured: a further move of 2 hours was left alone, alarm unchanged.

## reminders-lost-on-restart
Phone emulator (Pixel 8, API 36), 2026-12-23, parent main 75b8ca52 plus the unrelated reminders commit. From `dumpsys alarm`:
- Two reminders set: alarms at 14:55 and 16:25.
- After a restart, app not opened: no alarms.
- After opening the app: both alarms back.

## search-lost-on-back
Same build and emulator, made-up library of 200 movies.
- 01: Movies searched for 000150, one result.
- 02: after opening that title and pressing Back: search closed, full list shown.
