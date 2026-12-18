# Challenge: Filehasher (working solution)

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

This is the working solution to the Filehasher challenge described in [filehasher-1](../filehasher-1/README.md#the-challenge). In short, the victim app sends an implicit `com.mobiotsec.intent.action.HASHFILE` intent (`text/plain`) with a FileProvider `content://` URI, and logs the flag if the returned `hash` extra equals the file's SHA-256.

## Solution

[`HashMe.java`](app/src/main/java/com/example/maliciousapp/HashMe.java) is an exported activity that extends `android.app.Activity` and has no layout. It is registered for the victim's action and MIME type in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml):

```xml
<activity android:name="com.example.maliciousapp.HashMe" android:exported="true">
    <intent-filter>
        <action android:name="com.mobiotsec.intent.action.HASHFILE" />
        <category android:name="android.intent.category.DEFAULT" />
        <data android:mimeType="text/plain"/>
    </intent-filter>
</activity>
```

In `onStart()` it reads the URI from the intent and opens it through `ContentResolver`. It then SHA-256-hashes the content, puts the hex digest in the `hash` extra of the result intent, and finishes with `RESULT_OK`.

## Evidence

[`filehasher_logs.txt`](filehasher_logs.txt). PID 6679 is the victim and PID 6746 is `HashMe`:

```
09-21 16:15:09.060  6679 I MOBIOTSEC: /data/YM3oPnYG.dat
09-21 16:15:09.688  6746 I MOBIOTSEC: Dat: content://com.example.victimapp.fileprovider/data/YM3oPnYG.dat
09-21 16:15:09.706  6746 I MOBIOTSEC: Hash String: YXIGwdxJwMcaNSMOYQz
09-21 16:15:09.725  6746 I MOBIOTSEC: Hash SHA256: a592816cedf1d57ea9228d7ba1145256d4d9764efc78b70bcc58b5b4922f305c
09-21 16:15:09.780  6679 I MOBIOTSEC: Good job! The expected hash and the received hash match! The flag is FLAG{piger_ipse_sibi_obstat}
```

## Flag

`FLAG{piger_ipse_sibi_obstat}`

## What made it work

Compared with [attempt 1](../filehasher-1/), this version:
- uses a plain `Activity` with no UI work, instead of `AppCompatActivity` with `EdgeToEdge`
- always returns a result
- declares the activity by its fully qualified name

The logs prove only that this version worked. They don't show which of these changes was the fix.

## Mitigation and detection

See [filehasher-1](../filehasher-1/README.md#mitigation-victim-side).

- Victims should use explicit intents, or check the signature of the app that handles them.
- Defenders can flag third-party apps that declare filters for other vendors' custom actions.
