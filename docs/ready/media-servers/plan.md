# Media servers in small pieces: the plan

Written 2026-12-26 for issue [238](https://github.com/jonzey231/AerioTV-Android/issues/238), at the fork owner's wish. **Stays on the fork. Nothing is
built from it until the maintainer says yes, and the order is his to choose.**

**Where it stands.** EnhancedMain has all of it: about 13,600 lines in `core/media` and `feature/mediaserver`, used from 32 other files, with about
20,000 lines of tests. Pull request 216 offered it whole and was closed. The issue promises small pieces, Plex first, sign-ins that stay on
the device, and both apps kept level.

**The pieces**

| # | What a person gets | Code there is now | What it touches in his app |
|---|---|---|---|
| 1 | Sign in to Plex in Settings, pick a server, look through its library in a list of its own | about 2,650 lines | Settings, navigation, image loading, log masking. No database change |
| 2 | Play from that list, resume, and tell the server what was watched | about 1,000 lines, 230 more in the player | Player and saved progress |
| 3 | Server titles in Movies and TV Shows. A title in both places shows once, with a button for each | about 1,500 lines, 250 more for the database | The Movies and TV Shows tabs, title pages, a database upgrade |
| 4 | Continue Watching, the watchlist, a sign-in per profile, a step in first setup | about 1,650 lines | Profiles, first setup, Continue Watching |
| Only if wanted | Emby and Jellyfin | about 2,750 lines | Settings |
| Only if wanted | Asking for titles through Seerr | about 2,950 lines | Search, title pages, notices |
| Never | Sharing sign-ins between devices | about 1,150 lines | Left out, as the issue promises |

The sizes are lines on EnhancedMain, sorted by file, without tests. They show proportion, not the size of a pull request: a first version for Plex alone
can be simpler, and the list in 1 has to be cut loose from the rest. Pieces 1, 3 and 4 may each need more than one pull request.

**Order.** 1 comes first. A list that cannot play is of little use, so 2 should follow closely, or be ready when 1 is offered. 3 is the largest risk:
it changes pages everybody uses, so it waits until 1 and 2 have been in use for a while.

**True for every piece**
- With nobody signed in, nothing changes: no request, no database read, no background work.
- Tokens and addresses are encrypted on the device, travel in headers only, and are masked in logs.
- No sync, agent guidance or CI files.
- Made-up servers in the tests, then the emulators, then a real Plex server on a TV. Apple gets the same piece before the next one starts.

**What to ask him first**
1. A list of its own to begin with, or straight into Movies and TV Shows?
2. Plex only, or are Emby and Jellyfin welcome later?
3. Is asking for titles (Seerr) in or out?
4. Pieces 1 and 2 together, or apart?

**When he says yes:** cut `ready/media-1-plex-sign-in` from his main that day, one piece at a time, with a pack like the others. Not before, because
the pieces depend on his order and go out of date with each of his releases. Apple needs a Mac build, which there is none for yet.

**What would change this plan:** a no, which keeps it on the fork, or media server work of his own, which these pieces should then fit.
