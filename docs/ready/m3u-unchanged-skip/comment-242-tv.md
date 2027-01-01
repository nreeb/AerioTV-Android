I have now tried this on a real TV. It has the same fault there, and the fix works.

Chromecast HD, Android 14, `main` at da8ce45f and the same with only my fix, with a test M3U playlist of 7,894 channels from a server that says whether the list changed (an ETag):

| Background refresh | `main` | With my fix |
|---|---|---|
| The same playlist is downloaded again | 4 of 4 times, 856 KB each | 0 of 4 |
| A changed playlist is downloaded and shown | Yes | Yes |

Not tried: a real provider. If a provider's server does not say whether the list changed, it is downloaded every time, as now.
