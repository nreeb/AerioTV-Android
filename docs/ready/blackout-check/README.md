# Blackout check (feature request): needs a decision first

Nothing built for the parent yet. The fork's version is in EnhancedMain (fork PRs 32 and 50). A208 and P143 were
answered "ask first", with two objections: a text recognition library, and a stream address the app does not use.

**What goes when both are dropped** (read in our code and in Dispatcharr 0.35.1, 2026-12-25):

- The address `/proxy/ts/stream/<stream hash>` plays one feed for one viewer. It is the only way for an account that is
  not an administrator: `change_stream` and `next_stream` are administrator only.
- The library reads "not available in your region" off the picture. Without it the app cannot tell a blackout notice
  from any other still picture, so the automatic check goes.

**What can be asked for**

| | What people get | Cost |
|---|---|---|
| A. Ask first, with both parts explained | The full feature, if they accept the address or the library | No work until they answer |
| B. Administrators only | "Blackout detected" goes through the feeds with the app's own Switch Stream until the picture changes | Every viewer of that channel is switched too. Little more than Switch Stream by hand |
| C. Do not ask | Stays in the fork | None |

Suggested: A, as a question and without code. B helps few people and changes the channel for others.
