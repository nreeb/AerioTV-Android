# Older past days missing from the guide after a new start (bug 42, Apple only)

Not logged yet. Apple branch `ready/guide-past-days-kept` on the Apple fork, one commit (`d8f7ac1d`) on the parent's main at 0b82d855; the change is
`change.patch`. Issue text: `issue-draft.md`, for the Apple app's own list.

**Check, 2026-12-29** ([run 52547334165](https://github.com/nreeb/AerioTV/actions/runs/52547334165)): Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, a made-up
Dispatcharr server with 100 channels and 14 past days, half of the channels with 14 days of catch-up. A fresh install, two starts, 3 rounds on each version.
The parent stored 2.7 to 2.8 past days each time, the fix 14. The second start asked for no day older than 3 on either. Numbers: `apple-tv.txt`.

The stored guide was counted. The guide itself was not scrolled back: going back there only reads the stored guide (`ensureResidentRange`, read). The run's
pictures show the present only, so they prove nothing here. Not tried: an iPhone or a real Apple TV. No unit test.

On EnhancedMain the save waits for the filler cleanup that only the fork has, so it cannot write filler back. That version gets its own run of the same check
before it is merged.

Android does not have this: its own run for issue 259 found the past days stored. Roku was not checked.
