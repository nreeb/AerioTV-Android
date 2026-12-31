**Apple TV: not affected, as far as I can tell**

I ran the same kind of feed on the Apple TV simulator (tvOS 26.5) with the current Apple code (1.8.45): silent for 4 to 10 seconds in every 30, then all of it at once.

- 6 plays on 3 channels, 20 minutes in all. The app never took the feed for a slow one. It held after a freeze to rebuild its buffer 15 times and skipped that 0 times.
- A feed that really is too slow (0.7 of real time) was still recognized as slow, 10 times in one 2 minute play.

The reason is in how the rate is measured. On Android the 30 seconds include the silence that is going on at that moment. On Apple they end at the last piece of video that came in, so the silence does not count against the feed.

The picture still stood still during the longest silences on Apple TV: about 2.7 times on a first play and 1.7 times on the next, 11 to 13 seconds in all per play. That is the silence itself, not this bug.

So the fix is only needed on Android. I tried a made-up feed on a simulator, not a real channel on an Apple TV.
