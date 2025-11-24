# Challenge: Filehasher 1

This challenge is focused on identifying insecure logging within an Android application. The goal is to find a flag that the application leaks through Android's logging system (`logcat`) upon startup.

## Vulnerability Category

*   **Insecure Data Storage:** Leaking sensitive data via logs.
*   **Reverse Engineering:** Analyzing the APK to understand its behavior.

## Tools Used

*   **`adb`**: To install the APK and view logs (`logcat`).
*   **`jadx-gui` or `apktool`**: To decompile and analyze the APK's source code.
*   **Android Emulator or Device**: To run the application.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The provided `filehasher_checker.py` script installs and runs the `victim.apk`, and then immediately captures logs using `adb logcat -s MOBIOTSEC`. This strongly suggests that the application is logging sensitive information, tagged with "MOBIOTSEC", at startup.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling the APK.)*

1.  Decompile the `victim.apk` using `jadx-gui`.
2.  Search for the string "MOBIOTSEC" to locate where the logging occurs in the source code.
3.  Analyze the code block where the logging happens. What information is being logged? Is it a hardcoded string, or is it the result of some computation?
4.  Examine the `AndroidManifest.xml` for any unusual permissions or components, although for insecure logging, this is often not required.

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

1.  Install the `victim.apk` on an Android emulator or device:
    ```bash
    adb install victim.apk
    ```
2.  Start monitoring the logs, filtering for the "MOBIOTSEC" tag:
    ```bash
    adb logcat -s MOBIOTSEC
    ```
3.  Launch the application either manually from the device's launcher or via `adb`:
    ```bash
    adb shell am start -n <package_name>/<main_activity_name>
    ```
    *(You can find the package name and main activity from the static analysis step).*
4.  Observe the output in the `logcat` terminal. The flag should be printed there.

### 4. The Flag

*(You would place the discovered flag here.)*

## Mitigation

Leaking sensitive information to logs is a common security vulnerability. In a production application, developers should ensure that no sensitive data (passwords, API keys, personal user data, etc.) is ever printed to public logs.

*   Use Android's `BuildConfig.DEBUG` flag to ensure logging only occurs in debug builds.
*   Sanitize all data before logging.
*   Implement a robust logging policy that defines what can and cannot be logged.
