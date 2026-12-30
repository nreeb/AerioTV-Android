# TV test 6: the logged bugs and features on a real TV

**State, 2026-12-29:** `groups`, `order`, `banner`, `hints`, `season`, `search`, `errors` and `blackout` are done on the Chromecast HD, over Tailscale, because
they do not depend on smooth video. Results: `ledger-evidence`, folder `tv-test-6`. Only the player step of `hints` has no result; it is corrected since.
**Still to do, on the TV's own network and with a new yes from the fork owner:** `late` (from the start), `stuck`, `startover`, `stale`, `tiles`, `jump`,
`silentpart`, `sync`, `cutoff`, and `hints` once more. Look at the TV itself first: every picture with video has a black area, mostly at the upper left, on
both builds, and so have two of TV test 4 (`b-*-player-typed-12417.png`). The emulator's have none with the same clip. It is not known whether the
screenshot, the link or the TV makes it.

**Use build run 52180945414 and the newest scripts of EnhancedMain.** The builds are kept until 2027-01-10. If another run of these scripts is going on the
same laptop, set `LEDGER_PORT_SHIFT=10000`. A run that stops keeps a picture and a log only while the test app is in front.
Every item below has passed on the emulator. The corrected steps of `errors` passed on the emulator on
2026-12-27, all three parts.

Asked for by the fork owner, 2026-12-27: every open issue without a result from a real TV gets one, on the Chromecast HD.
The laptop session runs it; the same script as on the emulator does the pressing (`.github/ledger/real-tv.sh`).

## Safety
- The Chromecast only, never the Sony TV. `TV_MODEL=Chromecast` makes the script stop on any other model.
- Only `com.aeriotv.android.ledger`. The script refuses an APK of any other name, compares the owner's app before and after,
  and removes the test app at the end, also after a failure.
- No clock change, no system setting, no reboot. Made-up servers on the laptop over `adb reverse`; nothing goes to a real server.
- Not while someone is watching. If the owner needs the TV, stop the script; every item stands alone and can be run later.

## Run
Builds: run 52180945414 of "Ledger TV builds". All are the parent's main 75b8ca52, one of
them as it is and each other one with a single `ready/` change. One throwaway key per run, so take all of them from one run.

```bash
gh run download 52180945414 -R nreeb/AerioTV-Android -D C:/ledger/builds
export ANDROID_SERIAL=<the Chromecast> TV_MODEL=Chromecast      # PYTHON=python if there is no python3
bash .github/ledger/real-tv.sh C:/ledger/builds C:/ledger/out late
```

`late` first, on its own, as a trial. Then the others in this order, several in one call if that is easier:

| Item | Issue | What it shows |
|---|---|---|
| `late` | 272 | a server silent for 20 s: is the player rebuilt, and when is there a picture |
| `groups` | 270 | is a moved group hidden |
| `order` | 273 | which channel All Channels starts with |
| `stuck` | 271 | a feed that cannot be decoded: "Reconnecting..." or a card with Retry |
| `startover` | 274, 275 | Play from Beginning, Watch from Start. Waits for minute 5 to 30 of an hour by itself |
| `stale` | 265 | a closed channel that starts again |
| `banner` | 266 | "1440 h left" on channels without a guide |
| `errors` | 267 | the words for a failed playlist. Its third part is new on a TV; the emulator tries it first |
| `blackout` | 268 | the fixed build only |
| `hints` | 269 | How to record |
| `season` | 262 | the fixed build only |
| `search` | 260 | the fixed build only |
| `tiles` | 276 | Multiview with a server silent for 20 s |
| `jump` | 257 | a refreshed playlist takes the player back to an earlier channel |
| `silentpart` | 256 | a movie whose server goes silent on one part |
| `sync` | 258 | Audio Sync for each channel, and whether the remote can leave its slider |
| `cutoff` | 277 | a channel that is cut off, and a next connection that sends nothing. Last |

The other issues have a TV result already, except: 250 (the overnight test) and 241 to 244
and 259, which are about storage or need a restart. 243 is not tried on this TV, because it needs a reboot.

## Report
Push `out` to `ledger-evidence`, folder `tv-test-6/<item>/`, as it is, each item when it is done and not all at the end. Look at the
pictures first: nothing of the owner's own may be on them. A run that stopped is a result too, with its `-stopped.png` and `.log`.
If the script itself is at fault, fix it in place, say what was changed, and go on.
Nothing is posted on a parent repository.
