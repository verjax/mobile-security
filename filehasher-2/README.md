# Challenge: Filehasher 2

This is the second challenge focused on insecure logging. While the methodology is similar to the first, the underlying application code is different, requiring a separate analysis to find the flag. The goal is to find the flag that the application leaks via Android's logging system (`logcat`).

## Vulnerability Category

*   **Insecure Data Storage:** Leaking sensitive data via logs.
*   **Reverse Engineering:** Analyzing the APK to understand its behavior.

## Tools Used

*   **`adb`**: To install the APK and view logs (`logcat`).
*   **`jadx-gui` or `apktool`**: To decompile and analyze the APK's source code.
*   **Android Emulator or Device**: To run the application.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The provided `filehasher_checker.py` script is identical to the one from the first challenge. It installs and runs the `victim.apk`, then captures logs using `adb logcat -s MOBIOTSEC`. This confirms the vulnerability is related to insecure logging.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling this specific APK.)*

1.  Decompile the `victim.apk` for this challenge using `jadx-gui`.
2.  Search for the string "MOBIOTSEC" to locate the logging code.
3.  Analyze the code. How does it differ from the first challenge? Is the flag generated differently?

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

1.  Install this challenge's `victim.apk`:
    ```bash
    adb install victim.apk
    ```
2.  Monitor the logs for the "MOBIOTSEC" tag:
    ```bash
    adb logcat -s MOBIOTSEC
    ```
3.  Launch the application:
    ```bash
    adb shell am start -n <package_name>/<main_activity_name>
    ```
4.  Observe the output in `logcat` to find the flag.

### 4. The Flag

*(You would place the discovered flag for this specific challenge here.)*

## Mitigation

The mitigation for this vulnerability is the same as for the first challenge. Sensitive information should never be sent to production logs.

*   Use `BuildConfig.DEBUG` to ensure logging only occurs in debug builds.
*   Sanitize all data before logging.
*   Implement a robust logging policy.
