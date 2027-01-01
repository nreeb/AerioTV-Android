# Catch-up stays at "Loading..." after a skip the server cannot play (bug 38, Apple only)

Not logged yet. Apple branch `ready/catchup-skip-error` on the Apple fork, one commit (`d76c6bed`) on the parent's main at 0b82d855; the change is
`change.patch`. Issue text: `issue-draft.md`, for the Apple app's own list. In the Apple fork's EnhancedMain since its PR 72, 2027-01-01.

**Check, 2027-01-01** ([run 53168422500](https://github.com/nreeb/AerioTV/actions/runs/53168422500) and
[run 53183428780](https://github.com/nreeb/AerioTV/actions/runs/53183428780)): Apple TV simulator, tvOS 26.5, a made-up server. The parent stayed at
"Loading..." 7 of 7: skip then 404, skip then nothing, next part refused with 404, two of each, and skip then 502 once. With the fix a message came 7 of 7,
on screen at the first look 13 to 17 s after the key press, except for the 502, which tries for over 30 s first. A skip to a good place played on, 1 of 1. Never more than one
connection at once. Steps and server log: `apple-tv.txt`. Pictures:
[round 1](https://github.com/nreeb/AerioTV/tree/ci-screenshots/evidence-catchup_skip/53168422500),
[round 2](https://github.com/nreeb/AerioTV/tree/ci-screenshots/evidence-catchup_skip/53183428780). All looked at.

Run 53168422500 is marked cancelled: it reached its two-hour limit after round 1. The first try of the other run lost its Mac while building. Unit test:
`Scripts/catchup-window-tests`.

EnhancedMain also has Watch from Start, where a program that is still on waits for its next part. That stays as it was, by reading; the merged version passed
the logic tests and was not run on a simulator itself.

Not tried: leaving the program and coming back to it (the same cause, by reading), an iPhone, a real Apple TV, a real provider. Android shows a card with
Retry (read). Roku was not checked.
