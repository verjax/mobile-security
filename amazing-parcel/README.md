# Challenge: Amazing Parcel

This challenge explores vulnerabilities in Android's `Parcelable` serialization, a common mechanism for high-performance Inter-Process Communication (IPC). The goal is to craft a malicious `Parcelable` object that, when processed by the victim application, leaks a flag.

## Vulnerability Category

*   **Insecure Inter-Process Communication (IPC):** Exploiting how data is passed between applications.
*   **`Parcelable` Type Confusion / Parcel Mismatch:** Tricking an application by sending it a `Parcelable` with a different structure than it expects.
*   **Reverse Engineering:** Analyzing both the victim and malicious APKs to understand their interaction.

## Tools Used

*   **`adb`**: To install APKs, send intents, and view logs.
*   **`jadx-gui` or `apktool`**: To decompile and analyze the source code of both APKs.
*   **Android Studio**: To build a malicious application to exploit the vulnerability.
*   **Android Emulator or Device**: To run the applications.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The checker script installs both a victim and a malicious APK, launches them in a specific sequence (`mal` -> `victim` -> `mal`), and then checks the logs. This, combined with the name "Amazing Parcel," strongly points to a `Parcelable`-based vulnerability. The malicious app likely sends a malformed `Parcelable` in an Intent to an exported component of the victim app.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling both APKs.)*

1.  **Analyze `victim.apk`:**
    *   Decompile the APK and examine the `AndroidManifest.xml`. Look for exported components (activities, services, receivers) that might receive intents from other apps.
    *   Find the code that handles incoming `Parcelable` objects. Look for custom classes that implement the `Parcelable` interface.
    *   Pay close attention to the `writeToParcel()` and the `CREATOR`'s `createFromParcel()` methods. A vulnerability often exists when the order or data types of `read` operations in `createFromParcel()` don't perfectly match the `write` operations.
2.  **Analyze `malicious_app.apk` (or build your own):**
    *   Analyze the pre-made malicious app to see how it crafts the exploit `Parcelable`.
    *   Alternatively, create a new Android project to build your own proof-of-concept exploit. You will need to replicate the victim's `Parcelable` class and then create a malicious version that writes data in a way that the victim will misinterpret upon reading.

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

1.  Install both the `victim.apk` and your `malicious.apk` on a device.
2.  Start monitoring logs: `adb logcat -s MOBIOTSEC`.
3.  From your malicious app, craft an Intent targeting the victim's vulnerable component.
4.  Create an instance of your malicious `Parcelable` object and add it as an extra to the Intent.
5.  Send the Intent (e.g., via `startActivity()` or `sendBroadcast()`).
6.  When the victim app receives the Intent and tries to unparcel the object, it should trigger the vulnerability, causing the flag to be computed and logged.
7.  Observe the flag in the `logcat` output.

### 4. The Flag

*(You would place the discovered flag here.)*

## Mitigation

To prevent `Parcelable` vulnerabilities:

*   **Do not export components unnecessarily.** If a component is only for internal use, set `android:exported="false"`.
*   **Validate incoming data.** Never trust data received from other applications, even when using `Parcelable`.
*   **Ensure `read` and `write` operations in `Parcelable` implementations are perfectly symmetrical** in type, quantity, and order.
*   Consider using a `Bundle` to pass data, which can add a layer of safety by using string keys, although it is less performant.
