<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/258 -->
A correction to what I wrote about the Apple app. It has an Audio Sync setting with the same 1000 ms limit, and the value is not kept there either, but only in the older mpv player, which is off by default. The normal player has no Audio Sync, so most people on iPhone, iPad and Apple TV never see it.

That makes the Apple half a bigger job than I made it sound. The normal player has no setting for a sound delay, so the app would have to move the sound's times itself while it prepares the live stream for it. Moving the sound earlier would also mean holding the picture back, so the channel would run a little further behind live.

I found this by reading the code of 1.8.45. I have not built or tried it on Apple.

What I ask for on Android stays the same and does not depend on this. If you want it on Apple too, I suggest treating that as a separate request.
