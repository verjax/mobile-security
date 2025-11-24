# Challenge: No Jumpstarts

This challenge explores the "Task Hijacking" vulnerability in Android, which stems from the misconfiguration of an activity's launch modes and task affinities. The goal is to create a malicious application that can steal the launch `Intent` of a victim application's activity, which in this case contains the flag.

## Vulnerability Category

*   **Task Hijacking:** Exploiting `android:taskAffinity` and `android:launchMode` to place a malicious activity into the victim's task stack.
*   **Insecure Component Configuration:** Misconfiguration of the `AndroidManifest.xml`.
*   **Information Leak:** Stealing sensitive data from another application's launch Intent.

## Tools Used

*   **`adb`**: To install APKs and view logs.
*   **`jadx-gui` or `apktool`**: To decompile the victim APK and analyze its `AndroidManifest.xml`.
*   **Android Studio**: To build the malicious app that will perform the task hijack.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The checker script is unique: it launches the victim app and explicitly passes the flag to it as an `Intent` extra. It then launches a malicious app, which is expected to read this flag and log it. This is a classic setup for a Task Hijacking vulnerability. The malicious app needs to insert itself into the victim's task to steal the Intent.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling the victim APK.)*

1.  Decompile `victim.apk` and open its `AndroidManifest.xml`.
2.  Locate the declaration for the main activity (the one launched by the checker script).
3.  Examine its attributes. The key attributes to look for are:
    *   `android:taskAffinity`: Is it set to a non-default, specific string?
    *   `android:launchMode`: Is it set to `singleInstance` or `singleTask`?
    A common vulnerable pattern is a specific `taskAffinity` combined with `launchMode="singleInstance"`.

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

The goal is to create a malicious app that shares the victim's task affinity, allowing it to be placed in the victim's task.

1.  **Create a Malicious App:**
    *   In Android Studio, create a new application.
    *   In its `AndroidManifest.xml`, declare your main activity. Critically, you must set its `android:taskAffinity` to the *exact same value* as the victim's `taskAffinity` you found during static analysis.
    *   Set `android:allowTaskReparenting="true"` can also be useful in some hijacking scenarios.
2.  **Steal the Intent:**
    *   In your malicious activity's `onCreate()` or `onNewIntent()` method, you can now access the Intent that started the root activity of the task (the victim's activity).
    *   Use `getIntent()` and then `getExtras()` to retrieve the flag that was passed to the victim.
    *   Log the flag using the "MOBIOTSEC" tag: `Log.d("MOBIOTSEC", "Stolen Flag: " + flag);`
3.  **Execute the Exploit:**
    *   Install the `victim.apk`.
    *   Install your malicious app.
    *   Start monitoring logs: `adb logcat -s MOBIOTSEC`.
    *   Run the checker script's launch sequence (or replicate it manually):
        ```bash
        # Launch victim with the flag (the checker does this)
        adb shell am start -n <victim_package>/<victim_activity> --es flag "FLAG{...}"

        # Launch your malicious app
        adb shell am start -n <your_package>/<your_activity>
        ```
    *   When your malicious activity starts, it will hijack the task, read the intent, and log the flag.

### 4. The Flag

The flag is provided in the checker script: `FLAG{virtus_unita_fortior}`. The challenge is not to find the flag, but to prove you can steal it.

## Mitigation

*   **Avoid `singleInstance`:** This launch mode is rarely needed and is a common source of task hijacking vulnerabilities.
*   **Do not set a custom `taskAffinity`** unless you have a very specific and well-understood reason. If you do, be aware of the security implications.
*   **Set `android:allowTaskReparenting="false"`** for sensitive activities to prevent them from being moved to another task.
*   **Protect sensitive activities with permissions** to prevent them from being launched by unauthorized apps in the first place.
