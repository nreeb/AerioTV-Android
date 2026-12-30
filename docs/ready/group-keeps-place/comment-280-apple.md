The Apple TV app has the same fault, and I built and tried the same fix there.

Apple TV 4K simulator, tvOS 26.5, Xcode 26.6, on top of `main` of the Apple app at 0b82d855. A made-up playlist with six groups, Manage Groups in Manual order. I moved Music up one place with the remote, took one group out of the playlist and started the app again, moved Music up once more, put the group back and started the app again.

| The group that was away | As now, it came back | With the change, it came back |
|---|---|---|
| Hockey \| AHL, was after Hockey \| NHL | at the bottom | after Hockey \| NHL |
| News, was after Hockey \| AHL | at the bottom | after Hockey \| AHL |
| Hockey \| NHL, was right after All Channels | at the bottom | right after All Channels |

As now, with Hockey | AHL gone from its place and at the bottom of the list, below the edge:

![Manage Groups as now](https://raw.githubusercontent.com/nreeb/AerioTV/16e8ac10cd52181d992dbf1cc4802bbf3d7e2cf2/evidence-group_keep/52601648911/tvOS-parent-round1-step3-before.png)

With the change:

![Manage Groups with the change](https://raw.githubusercontent.com/nreeb/AerioTV/16e8ac10cd52181d992dbf1cc4802bbf3d7e2cf2/evidence-group_keep/52601648911/tvOS-fix-round1-step3-before.png)

Three rounds each, with a new install every time. Not tried: an iPhone, a real Apple TV or a Dispatcharr server.

I have the Apple change ready with tests if you want it.
