<!-- For the fork owner to post on https://github.com/jonzey231/AerioTV-Android/issues/257 -->
The steps above miss one thing: the new playlist has to differ from the old one, for example in one channel name. When the refresh brings exactly the same list, the player stays on channel 2, also on `main`.

I ran it again on a TV emulator with Android 14, three times each. The playlist takes 60 s to arrive. I open channel 3, change to channel 2, and wait for the list.

| | `main` | With my fix |
|---|---|---|
| The new list has changed channel names | goes back to channel 3 by itself, **3 of 3** | stays on channel 2, 3 of 3 |
| The new list is the same as the old one | stays on channel 2, 3 of 3 | stays on channel 2, 3 of 3 |

What the test server saw on `main`, in seconds after the list was asked for:

```
29.3  channel 3
40.2  channel 2
60.1  list sent
64.5  channel 3  <- by itself
```

Not tried: a real TV, or a real server.
