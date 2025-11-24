# Challenge: Just Listen

This challenge focuses on insecure `Broadcast` transmissions, a common form of Inter-Process Communication (IPC) on Android. The objective is to intercept a broadcast sent by the victim application to capture a flag.

## Vulnerability Category

*   **Insecure Inter-Process Communication (IPC):** Specifically, unprotected `Broadcast` intents.
*   **Information Leak:** The victim application leaks sensitive data to any application that is "listening".
*   **Reverse Engineering:** Analyzing the victim APK to identify the broadcast's action string and the data it contains.

## Tools Used

*   **`adb`**: To install APKs and view logs.
*   **`jadx-gui` or `apktool`**: To decompile the victim APK.
*   **Android Studio**: To build a malicious application with a `BroadcastReceiver` to intercept the flag.
*   **`drozer`**: Can be used to sniff for broadcast intents.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The checker script installs and launches a malicious app *before* launching the victim app. This, combined with the name "Just Listen," strongly implies that the malicious app sets up a `BroadcastReceiver` to intercept a broadcast sent by the victim upon startup.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling the victim APK.)*

1.  Decompile `victim.apk` and analyze its source code.
2.  Search for calls to `sendBroadcast()`.
3.  Identify the `Intent` being broadcast. Note its "action" string and any data being added as "extras". The flag is likely one of the extras.
4.  Check if the broadcast is protected by a permission. In this case, it is likely not.
5.  Also, check the `AndroidManifest.xml` for any statically registered receivers, though the vulnerability is more likely in dynamically sent broadcasts.

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

You will need to create a malicious app that can receive the broadcast.

1.  **Create a Malicious App:**
    *   In Android Studio, create a new application.
    *   Define a `BroadcastReceiver` class. Inside its `onReceive()` method, extract the extras from the incoming `Intent`. The flag should be among them.
    *   Log the extracted flag using the "MOBIOTSEC" tag: `Log.d("MOBIOTSEC", "Flag: " + flag);`
2.  **Register the Receiver:**
    *   Register your receiver in the `AndroidManifest.xml` with an `<intent-filter>` that matches the "action" string you discovered during static analysis.
    ```xml
    <receiver android:name=".MaliciousReceiver" android:exported="true">
        <intent-filter>
            <action android:name="<the_action_string_from_victim>" />
        </intent-filter>
    </receiver>
    ```
3.  **Execute the Exploit:**
    *   Install your malicious app on the device.
    *   Install the `victim.apk`.
    *   Start monitoring logs: `adb logcat -s MOBIOTSEC`.
    *   Launch the `victim.apk`. It will send the broadcast, your app will receive it, and the flag will appear in the logs.

### 4. The Flag

*(You would place the discovered flag here.)*

## Mitigation

*   **Use `LocalBroadcastManager`:** If broadcasts are only meant for internal use within your app, use `LocalBroadcastManager` which is much more secure as it doesn't leave the app's process.
*   **Use Explicit Broadcasts:** Whenever possible, send broadcasts to a specific component (`intent.setComponent(...)`) instead of using implicit intents (relying on action strings).
*   **Enforce Permissions:** Protect broadcasts with custom permissions. The sender can require the receiver to hold a certain permission, and vice-versa.
    ```java
    // Sender
    sendBroadcast(intent, "com.example.my_permission");

    // Receiver's Manifest
    <uses-permission android:name="com.example.my_permission" />
    ```
