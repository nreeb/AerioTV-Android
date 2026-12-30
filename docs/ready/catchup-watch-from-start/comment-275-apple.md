I built and tried this for the Apple TV app as well.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, on top of `main` of the Apple app at 0b82d855. A made-up Dispatcharr server that sends what it has recorded so far of a program and then ends the stream.

| | As now | With the change |
|---|---|---|
| Menu of a program that is on, channel with catch-up | Watch, Record from Now | Watch, **Watch from Start**, Record from Now |
| Watch from Start opens | not there | the beginning of the program |
| Skipping forward | | stops about a minute behind live |
| When the recorded part ends | | "Waiting for more of this program", then goes on by itself (3 of 3 times) |
| When the server has stopped recording | | asks three more times, a minute apart, then says "No more of this program is available yet" |

It never had two connections open to the server at the same time.

The menu with the change:

![The menu with Watch from Start](https://raw.githubusercontent.com/nreeb/AerioTV/ea7ecc0d6b8d7e778db055c7a0229ce272acda00/evidence-catchup_start/52631737713/tvOS-fix1-now-6-on-now-menu.png)

When nothing more comes:

![No more of this program is available yet](https://raw.githubusercontent.com/nreeb/AerioTV/ea7ecc0d6b8d7e778db055c7a0229ce272acda00/evidence-catchup_start/52631737713/tvOS-fix1-stopped-b-no-more.png)

One run of the whole thing. An earlier run showed the menu and the start as well, then the simulator froze, and I don't know why. The second run, with a freshly started simulator for each part, had no trouble.

Not tried: an iPhone, a real Apple TV, a real provider, or going back in the program after the last message.

I have the Apple change ready with tests if you want it. It builds on the one for #274.
