# Challenge: No Jumpstarts

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

## The challenge

The victim app `com.mobiotsec.nojumpstarts` has a chain of activities: `Main → A → B → C`. Each hop is meant to be allowed only if the intent carries:
- `authmsg`: the hop chain, e.g. `Main-to-A/A-to-B`
- `authsign`: an RSA `SHA256withRSA` signature over that message

Activity `C` holds the flag (the checker starts the victim with `--es flag FLAG{…}`) and returns it in the result intent. The aim is to "jump-start" straight to `C`.

## Solution

1. **Recover the signing key.** [`Main.java`](app/src/main/java/com/example/myapplication/Main.java) reproduces the victim's own helper class: `sign`, `verify`, `buildIntent` and the RSA key pair **hard-coded in the victim APK**. With that private key, anyone can make valid `authsign` values.
2. **Jump to `C`.** [`MainActivity.onStart()`](app/src/main/java/com/example/myapplication/MainActivity.java) sends an explicit intent to `com.mobiotsec.nojumpstarts.C`:
   - `authmsg = "Main-to-A/A-to-B/B-to-C"`
   - `authsign = Main.sign("Main-to-A")`

   It sends this with `startActivityForResult(…, 1)`, and `onActivityResult` logs `data.getStringExtra("flag")`.

Note: the signature covers only `"Main-to-A"`, not the full chain sent in `authmsg`. Whether that was deliberate (e.g. the victim only verifies the first hop) isn't recorded (see open questions).

## Evidence

[`nojumpstarts.txt`](nojumpstarts.txt), the complete run. PID 11317 is the malicious app and PID 11203 is the victim:

```
09-21 21:11:47.039 11317 I MOBIOTSEC: onCreate
09-21 21:11:47.042 11317 I MOBIOTSEC: onStart
09-21 21:11:47.197 11203 E MOBIOTSEC: flag set correctly: FLAG{virtus_unita_fortior}
09-21 21:11:47.197 11203 I MOBIOTSEC: onStart
09-21 21:11:47.325 11317 I MOBIOTSEC: Sent malicious intent
```

## Result

**Not proven by this log.** The `flag set correctly` line is the victim confirming the flag **the checker passed to it** at launch ([`nojumpstarts_checker.py`](nojumpstarts_checker.py) runs `am start … --es flag FLAG{virtus_unita_fortior}`). The malicious app's `onActivityResult` line (`key: 1 FLAG{…}`) never appears, so this capture doesn't show the exploit receiving the flag back from `C`.

## Mitigation (victim side)

- Never ship a private key in an APK. Anything in the APK can be extracted with jadx. Sign on a server, or use Android Keystore keys that can't be exported.
- Don't export internal activities (`A`, `B`, `C`). Intra-app navigation doesn't need `exported="true"`, and that removes the whole attack surface.
- If chained authorisation is needed, sign the full message and verify every hop.

## Detection note

Hard-coded private keys (`-----BEGIN RSA PRIVATE KEY-----`) are a standard secret-scanning finding. This kind of APK should fail app vetting before it ships. In this repo that same key will trigger GitHub secret scanning even though it's public challenge material.

## Open questions

- Is there a later run where `onActivityResult` logged the flag?
- Was signing only `"Main-to-A"` intentional?
