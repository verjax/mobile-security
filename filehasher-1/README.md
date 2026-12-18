# Challenge: Filehasher (attempt 1)

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

`filehasher-1` and [`filehasher-2`](../filehasher-2/) are two solution apps for the **same** challenge. Both logs show the victim working on the same file (`/data/YM3oPnYG.dat`) on the same day. This first version did not get the flag; [filehasher-2](../filehasher-2/) did.

## The challenge

The victim app (`com.example.victimapp`) sends an implicit intent with:
- action `com.mobiotsec.intent.action.HASHFILE`
- MIME type `text/plain`
- a `content://` URI to one of its own files, exposed through its FileProvider

It waits for a result. If the returned `hash` extra matches the SHA-256 of the file, the victim logs the flag. So the task is to write an app that becomes the handler for that intent and computes the right hash.

## Solution in this folder

[`FileHasher.java`](app/src/main/java/com/example/maliciousapp/FileHasher.java) is an exported activity whose intent filter matches `HASHFILE` + `text/plain` (see [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml)). In `onStart()` it:
1. reads `getIntent().getData()`, the victim's content URI
2. opens it with `getContentResolver().openInputStream(uri)`. The victim grants read access through the FileProvider URI, so no storage permission is needed.
3. computes the SHA-256 of the content and hex-encodes it
4. returns it with `setResult(RESULT_OK, new Intent().putExtra("hash", hash))` and calls `finish()`

The checker ([`filehasher_checker.py`](filehasher_checker.py)) installs the victim and this app, starts the victim, and saves `adb logcat -s MOBIOTSEC` for 3 seconds.

## Evidence

[`filehasher_logs.txt`](filehasher_logs.txt), the complete output of this run:

```
09-21 12:18:35.686  9412  9412 I MOBIOTSEC: /data/YM3oPnYG.dat
```

Only the victim's first log line appears. None of `FileHasher`'s own `Dat:` / `Hash …` lines were logged, so in this run the victim's intent never reached (or never started) this activity.

## Result

No flag in this attempt. The working version is [filehasher-2](../filehasher-2/).

What changed between the two versions (from the code):
- `FileHasher` extends `AppCompatActivity` and calls `EdgeToEdge`/`setContentView` on a layout. `HashMe` in filehasher-2 extends plain `android.app.Activity` with no UI.
- `FileHasher` returns a result only inside `if (fileUri != null)`. `HashMe` always returns one.
- The manifest declares the activity with a relative name (`.FileHasher`). filehasher-2 uses the fully qualified name and an explicit `package` attribute.

Which of these caused the failure was not recorded (see open questions).

## Note on the hash

Both versions read the file with `BufferedReader.readLine()` and append lines **without** newlines, then hash the result. That only matches the victim's hash because this file is a single line (`YXIGwdxJwMcaNSMOYQz` in the filehasher-2 log). For multi-line files, hash the raw bytes instead.

## Mitigation (victim side)

- Don't send sensitive work to **implicit** intents. Any installed app can register a matching filter, and the user or the system may route the intent to it. Use an explicit component, or check the resolving package's signature before sending.
- Grant URI permissions as narrowly as possible (`FLAG_GRANT_READ_URI_PERMISSION` on one URI, never a whole provider path).

## Detection note

On a managed fleet, an app that declares an intent filter for another vendor's custom action (`com.mobiotsec.intent.action.HASHFILE`) is an intent-interception indicator. You can spot it statically from the APK manifest at app-vetting time.

## Open questions

- What made attempt 1 fail? Was the activity never chosen, or did it crash? Was there a logcat run without the `-s MOBIOTSEC` filter?
