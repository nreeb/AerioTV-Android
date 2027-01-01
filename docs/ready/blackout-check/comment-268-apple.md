**Apple TV: I built the same thing, and it works on the simulator**

Apple TV simulator (tvOS 26.5), the current Apple code (1.8.45) with only this change, made-up channels with three or two feeds. Every line twice:

| Channel | "Blackout detected" in Options | By itself |
|---|---|---|
| A notice on this feed and the next, a program on the third | plays the third feed, about 17 s after the press, 2 of 2 | the same, after the picture stood still for about a minute, 2 of 2 |
| Two notices that look different, then a program | takes the second notice for a program; a second press finds the program, 2 of 2 | finds the program, 2 of 2 |
| A notice on every feed | "All streams are blacked out for this channel." and back to where I was, 2 of 2 | not tried |
| A normal program | not tried | left alone for two minutes, 2 of 2 |

It never asked the server to switch the channel for other viewers. While one feed took over from the other, both were open for 0.4 seconds at most.

The menu:

![the menu](https://raw.githubusercontent.com/nreeb/AerioTV/51baa47edeba27dd085b5a9547f7087b5ef16778/evidence-blackout_tv/52997446017/tvOS-button-round1-press1-1-options.png)

While it looks:

![while it looks](https://raw.githubusercontent.com/nreeb/AerioTV/51baa47edeba27dd085b5a9547f7087b5ef16778/evidence-blackout_tv/52997446017/tvOS-button-round1-press1-2-checking.png)

The feed with the program:

![the feed with the program](https://raw.githubusercontent.com/nreeb/AerioTV/51baa47edeba27dd085b5a9547f7087b5ef16778/evidence-blackout_tv/52997446017/tvOS-button-round1-press1-3-says.png)

It does not read any text; it only looks at whether the picture moves. The check that runs by itself is a setting, off unless you turn it on. Not tried: a real blackout, a real Apple TV, and an iPhone.

The branch for Apple is ready if you want it: https://github.com/nreeb/AerioTV/tree/ready/blackout-check
