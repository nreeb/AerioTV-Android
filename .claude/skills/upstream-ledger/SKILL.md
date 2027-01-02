---
name: upstream-ledger
description: Prepare, log or track anything that goes to a parent project (issue, pull request, evidence, parity between the apps). Use before saying whether something went upstream, before cutting a branch for a parent, and after any answer from a maintainer.
---
# Upstream ledger

`docs/upstream-ledger.md` on this fork's EnhancedMain is the one master copy for all three apps
(Android, Apple, Roku). Its rules section says what the maintainers accept. Read it first, and update
the item's row in the same change that moves the item. Skills and agents have their master copy on
each fork's EnhancedMain too. None of these files ever goes in a branch offered to a parent.

**No work starts, and nothing is sent, without a row in the ledger.** A new bug, idea or parity gap gets
its row first, then the work. The parent's `CONTRIBUTING.md` is part of the process: read the current
one each time, because it can change.

## Before anything is sent
1. The fork owner names the item. Nothing is opened, edited or commented on a parent without that.
   A push to a fork branch behind an open parent pull request changes that pull request.
2. The fork owner logs issues. Draft the text from the parent's own issue form.
   Everything they have to log, post or correct goes on their "Issues to create" page (a private artifact
   on their account), ready to copy. Update it in the same turn as the result. Set by the fork owner 2027-01-01.
3. Reproduce the fault on the parent's unmodified code, and count the runs.
4. A pull request, even for a bug, waits for a go-ahead in an issue or on Discord. It links that
   discussion, answers the parent's template and says what the plan is for the other app.

## A branch that waits for an answer
- `ready/<item>`, cut from the parent's main branch (Roku: its dev branch) and never from
  EnhancedMain. One fix, with its test. Keep it local.
- Read the diff for things only the fork has: commit numbers, other fork features, guidance or CI files.
- Test the branch itself, not only the same change on EnhancedMain.
- Parity: look for the same fault in the other two apps by reading their code, then write "ready",
  "not needed" with the reason, or "missing" in the row. An Apple branch builds only on a Mac: copy it
  to a `sim/ready-<item>` branch on the Apple fork, and delete that once it passes.
- If reviewing it turns up a bug, fix EnhancedMain as well.

## A ready pack
The backlog is worked one item at a time. An item is ready when it has all of these, and is then logged only
when the fork owner says so:
1. The fault made to happen on the parent's unmodified code, with the number of runs.
2. A fix on a local `ready/<item>` branch, with its test.
3. The same steps on the fix, with numbers and screenshots from both.
4. A draft of the issue in the parent's form that says a fix is ready if it is wanted.
5. What was found for the other apps.

If the fault does not happen on the parent's code, say so in the row and take it off the bug list.

## Evidence
- Screenshots, logs and test servers go on the fork's `ledger-evidence` branch, one folder per item,
  with a README line giving device, date and branch. Link the folder from the row.
- Never include sign-ins, server addresses or playlist links.
- Say what was seen, on what, how many times, and what was not tried. A build or a unit test is not a
  device check.

## Keeping it true
Every merge into EnhancedMain, on any fork, adds its number to the backlog's last table, and a line in the
bug or feature list if the parent has the same fault or would want the feature.

When a parent closes or merges something, update its row, then look through the other open
descriptions for links to it and list those that are out of date.
