# Challenge: Just Listen

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

## The challenge

When it starts, the victim app sends an **implicit broadcast** with action `victim.app.FLAG_ANNOUNCEMENT`. The broadcast carries a `flag` extra: the flag encrypted with AES and Base64-encoded. Any app can register for that action and receive it.

## Solution

1. **Receive the broadcast.** [`MainActivity`](app/src/main/java/com/example/myapplication/MainActivity.java) registers a receiver at runtime:
   ```java
   ContextCompat.registerReceiver(this, new MyBroadcastReceiver(),
       new IntentFilter("victim.app.FLAG_ANNOUNCEMENT"), ContextCompat.RECEIVER_EXPORTED);
   ```
   `RECEIVER_EXPORTED` is required here because the broadcast comes from another app, and Android 14+ makes you state that explicitly for runtime receivers.
2. **Decrypt.** [`MyBroadcastReceiver`](app/src/main/java/com/example/myapplication/MyBroadcastReceiver.java) reads `getExtras().getString("flag")`, Base64-decodes it and decrypts it with `AES/ECB/PKCS5Padding`. The key `MobisecExamJuly2` is hard-coded in the victim app and was recovered from it.

The checker installs both apps, launches the malicious app (so its receiver is registered), waits 2 seconds, then launches the victim.

## Evidence

[`justlisten_logs.txt`](justlisten_logs.txt), the complete run. PID 10899 is the victim and PID 10854 is the receiver:

```
09-21 20:04:17.395 10899 E MOBIOTSEC: victimapp:: onCreate
09-21 20:04:17.422 10899 E MOBIOTSEC: victimapp:: setting the flag
09-21 20:04:17.423 10899 E MOBIOTSEC: victimapp:: broadcasting the flag
09-21 20:04:17.440 10854 I MOBIOTSEC: FLAG{carpe_diem}
```

The flag was intercepted and decrypted 17 ms after the broadcast.

## Flag

`FLAG{carpe_diem}`

## Mitigation (victim side)

- Never broadcast secrets implicitly. Use an explicit target package (`intent.setPackage(...)`), or require a signature-level receiver permission (`sendBroadcast(intent, "com.example.permission.X")`).
- Encrypting the payload didn't help: the key was hard-coded in the APK. ECB mode is also weak on its own. Use Keystore-backed keys and an authenticated mode such as AES-GCM.

## Detection note

From the manifest alone, this receiver is invisible, because it's registered at runtime. Static vetting therefore needs code analysis: `registerReceiver` calls with another vendor's action strings. At runtime, `dumpsys activity broadcasts` lists every receiver registered for an action, so an unexpected UID listening for `victim.app.FLAG_ANNOUNCEMENT` stands out.
