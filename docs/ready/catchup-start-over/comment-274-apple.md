I built and tried this for the Apple TV app as well.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, on top of `main` of the Apple app at 0b82d855. A made-up Dispatcharr server with catch-up. I watched part of a program that was over, went back to the guide and held Select on it:

| | As now | With the change |
|---|---|---|
| Menu | Watch | Watch, **Play from Beginning** |
| Watch goes to | about 3 minutes in, where I had left | not tried again |
| Play from Beginning goes to | not there | the start |

As now:

![The menu as now](https://raw.githubusercontent.com/nreeb/AerioTV/ea7ecc0d6b8d7e778db055c7a0229ce272acda00/evidence-catchup_start/52631737713/tvOS-parent1-past-4-before-menu.png)

With the change:

![The menu with Play from Beginning](https://raw.githubusercontent.com/nreeb/AerioTV/ea7ecc0d6b8d7e778db055c7a0229ce272acda00/evidence-catchup_start/52631737713/tvOS-fix1-past-4-before-menu.png)

I saw Play from Beginning start at the beginning in two runs, and the app as it is now in one. Not tried: an iPhone, a real Apple TV or a real server.

I have the Apple change ready with tests if you want it.
