# unchanged (issue 242): is a playlist that did not change downloaded again

Real Chromecast HD, Android 14, 2027-01-01, 11:34 to 12:37 US Mountain. Builds from run 52963617431 (parent main da8ce45f, and the same with only this change), scripts of
`ledger/tv-test-7`. A made-up M3U playlist of 7,894 channels without a guide, from a server that gives the list a tag (ETag) and answers 304 when the app sends the same tag back.
Background refreshes are made to run by turning Settings > General > Background Refresh off and on, with the app closed.

| | Parent | With the fix |
|---|---|---|
| Same list, 4 background refreshes | downloaded 4 of 4 times, 856,099 bytes each | 0 of 4, server answers 304, 0 bytes |
| Changed list, 1 refresh | downloaded, new names in the guide | downloaded, new names in the guide |

- **The fault happens on a real TV, and the fix works.**
- The size is the list as sent by this test server, not compressed.
- The names end in v2 at the end of the parent's part and in v3 at the end of the fix's part: the server keeps the list of the first part, and it changes once in each.
- On the parent one refresh ("same list 3") was cancelled the first time and ran at the retry. It counts once.
- The app was closed for the refreshes because an open app puts them off (issue 250).
- Not tried: a real provider. One that sends no tag and no date gains nothing.
- No crash while starting. The owner's app was the same before and after.
