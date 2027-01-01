**Apple TV: I built the same option, and it works on the simulator**

Apple TV simulator (tvOS 26.5), the current Apple code (1.8.45) with this change and the one for #280, which it builds on. A test M3U playlist in Manual order gets a new hockey group. Two rounds, each with another new group and the same result:

| Option | Where the new group is |
|---|---|
| Off | At the bottom, as today |
| On | Behind the last hockey group |
| Off again | At the bottom |
| On again, and after a restart | Behind the last hockey group |

The guide follows the same order.

With the option off:

![with the option off](https://raw.githubusercontent.com/nreeb/AerioTV/9fe7c0775368fd915fb8c91128c0da0453806051/evidence-group_similar/53054848739/tvOS-fix-round1-step2-off.png)

With the option on:

![with the option on](https://raw.githubusercontent.com/nreeb/AerioTV/9fe7c0775368fd915fb8c91128c0da0453806051/evidence-group_similar/53054848739/tvOS-fix-round1-step2-on.png)

My first version on Apple had a fault: opening the page already saved the new group at the bottom, so the option did nothing. That is fixed in the branch.

Not tried: a real Apple TV, an iPhone, and syncing the option between two devices.

The branch for Apple is ready if you want it: https://github.com/nreeb/AerioTV/tree/ready/new-groups-beside-similar
