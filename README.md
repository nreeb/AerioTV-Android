# Evidence for upstream issues and pull requests

Screenshots and logs that back the rows in `docs/upstream-ledger.md` on EnhancedMain. One folder per ledger item. Fork only; never part of a branch offered to a parent.

## reminders-follow-moved (parent issue 237)
Phone emulator (Pixel 8, API 36), 2026-12-23, branch `ready/reminders-follow-moved`, test M3U and XMLTV with made-up channels.
- 01: reminder set on Moving Show at 2:30 PM. Alarm at 14:25.
- 02: the guide moved it to 3:00 PM; after a refresh the reminder is on the new slot (Cancel Reminder). Alarm at 14:55. Log: `[REMINDER] 1 reminder(s) followed their program to a new time`.
- Not pictured: a further move of 2 hours was left alone, alarm unchanged.
