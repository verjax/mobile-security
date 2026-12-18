# Challenge: Amazing Parcel

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

## The challenge

The victim app (`com.example.victimapp`) has an exported `DispatchingActivity` that accepts the action `mobiotsec.PACKAGE_INCOMING`. It reads a `Parcelable` extra named `PACKAGE` of type `com.example.victimapp.AmazingPackage`. That object carries a target package and activity name, and its `nextRoute(Context)` method calls `startActivity` on that component **from inside the victim**.

The victim also has a non-exported `SecretActivity`. Other apps can't start it directly, but the victim's own code can.

## Solution

This is a confused-deputy attack: make the victim launch its own private activity for you.

1. **Recreate the parcelable class.** [`AmazingPackage.java`](app/src/main/java/com/example/maliciousapp/AmazingPackage.java) is the decompiled victim class (jadx output; note the `loaded from: classes3.dex` comment). It keeps its original package `com.example.victimapp`, so the parcel this app writes unmarshals into the victim's own class.
2. **Send the crafted object.** [`MainActivity.onStart()`](app/src/main/java/com/example/maliciousapp/MainActivity.java) does this:
   ```java
   AmazingPackage p = new AmazingPackage("com.example.victimapp",
                                         "com.example.victimapp.SecretActivity");
   Intent i = new Intent();
   i.setAction("mobiotsec.PACKAGE_INCOMING");
   i.setComponent(new ComponentName("com.example.victimapp",
                                    "com.example.victimapp.DispatchingActivity"));
   i.putExtra("PACKAGE", p);
   startActivity(i);
   ```
   `DispatchingActivity` unpacks it and calls `nextRoute()`, which starts `SecretActivity` with the victim's own identity.

The checker ([`amazing_parcel_checker.py`](amazing_parcel_checker.py)) installs both apps, launches the malicious app, then the victim, then the malicious app again, and captures `MOBIOTSEC` logcat.

## Evidence

[`amazing_parcel_logs.txt`](amazing_parcel_logs.txt), the complete run:

```
09-22 22:15:34.709  3979 I MOBIOTSEC: got your package
09-22 22:15:34.710  3979 I MOBIOTSEC: package is here
09-22 22:15:35.031  3979 I MOBIOTSEC: some very important secrets may be kept in this hidden secret activity, too bad its completely unreachable to you ;)
```

All three lines come from the victim process (PID 3979). The first two show `DispatchingActivity` received and unpacked the parcel. The third is logged by the hidden activity, which shows the redirect reached it.

## Result

The redirect into the non-exported activity worked. **No flag appears in the saved log** (see open questions).

## Mitigation (victim side)

- Never let caller-supplied data choose which component to start. Use an allow-list, or rebuild the intent from trusted values only.
- Don't export a "dispatcher" activity. If it must be exported, protect it with a signature-level permission.
- Don't treat `android:exported="false"` as access control when exported code inside the same app can be steered into starting that component. This is the same intent-redirection bug class Google Play flags.

## Detection note

The victim logs both the request and the hidden-activity launch, so the redirect leaves a trace. Detecting it at runtime would mean correlating an inbound IPC from a third-party UID with the launch of a non-exported component. Statically, flag exported activities that pass `getParcelableExtra(...)` values into `setComponent`/`startActivity`.

## Open questions

- Was the flag shown on screen in `SecretActivity` rather than logged, or did a later run log it?
- Did you modify the checker? It differs from the other challenges' checkers: it checks for running devices and launches the malicious app twice.
