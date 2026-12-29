# The whole guide is downloaded once for each channel it does not know (Apple only)

Bug 27. Branch `ready/guide-download-once` (`bd629735`, and `00f8ee9c`, which only lets the test build in strict Swift 6 mode) on the Apple fork, cut from the parent's main 0b82d855, with its test.
Logged 2026-12-29 on the Apple app's own list: https://github.com/jonzey231/AerioTV/issues/174. The text was `issue-draft.md`.

**Seen on the Apple TV simulator, 2026-12-29 (UTC), run 52399709832**, 2 rounds on each version, the same counts in both (`apple-tv.txt`).
Guide downloads at a first start, watched for 100 s, and at a second start, watched for 60 s:

| | Parent's main | With the fix |
|---|---|---|
| Ids not in the guide | 22, then 17 | 2, then 2 |
| Ids differ in upper and lower case only | 3, then 2 | 2, then 2 |
| Ids match | 2, then 2 | 2, then 2 |

So ids that differ only in case cost one download more, not twenty as feared from reading.

Pictures, ids not in the guide, the same on both: [parent](https://raw.githubusercontent.com/nreeb/AerioTV/027ab6affeaa24fb85ac2415082866db6d03ef11/evidence-guide_downloads/52399709832/tvOS-parent-round1-absent-first.png), [fix](https://raw.githubusercontent.com/nreeb/AerioTV/027ab6affeaa24fb85ac2415082866db6d03ef11/evidence-guide_downloads/52399709832/tvOS-fix-round1-absent-first.png).

**Not tried:** a real provider, a real Apple TV, an iPhone. Two downloads at a normal start are in both versions and were not looked at further.

**Other apps.** Android loads the guide once for each refresh, by reading. Roku has a fault of its own, bug 28.

**EnhancedMain** of the Apple fork had the same fault, by reading. It has the fix since its PR 63, 2026-12-29.
