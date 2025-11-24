# Challenge: Joke Provider

This challenge focuses on vulnerabilities within Android's `ContentProvider` component. The objective is to query a `ContentProvider` in the victim application and exploit a vulnerability to extract a hidden flag.

## Vulnerability Category

*   **Insecure `ContentProvider`:** Exposing data or functionality insecurely to other applications.
*   **SQL Injection:** A likely vector, where the provider's query method is vulnerable to injection in its selection parameters.
*   **Path Traversal:** A possible vector if the provider is used for accessing files.
*   **Reverse Engineering:** Analyzing the victim APK to discover the provider's URI and structure.

## Tools Used

*   **`adb`**: To install APKs and view logs.
*   **`jadx-gui` or `apktool`**: To decompile the victim APK.
*   **`drozer`**: An excellent tool for interacting with and exploiting content providers from the command line.
*   **Android Studio**: To build a malicious client app to query the provider.

## Analysis & Walkthrough

### 1. Initial Hypothesis

The checker script installs and runs both a victim and a malicious app, with the name "jokeprovider" pointing directly to a `ContentProvider` vulnerability. The malicious app likely queries the victim's provider, extracts the flag, and logs it.

### 2. Static Analysis

*(This is where you would describe your findings from decompiling the victim APK.)*

1.  Decompile `victim.apk` and inspect the `AndroidManifest.xml`. Find the `<provider>` tag to identify its `android:authorities` (the content URI) and the implementing class name. Note if it is `android:exported="true"`.
2.  Analyze the provider's class. Pay close attention to the `query()` method.
3.  Look for how the `selection`, `selectionArgs`, and `projection` parameters are used. If they are concatenated directly into a raw SQL query string, the provider is likely vulnerable to SQL injection.
4.  If the provider handles file URIs, check for path traversal vulnerabilities where parts of the URI could be manipulated with `../` to access unintended files.

### 3. Dynamic Analysis & Solution

*(This is where you would describe the steps to get the flag.)*

You can use `drozer` or a custom-built malicious app for this.

**Using `drozer`:**

1.  Install `drozer` and the `victim.apk` on a device.
2.  Find information about the provider:
    ```bash
    dz> run app.provider.info -a <package_name>
    ```
3.  Attempt to query the provider. If it's vulnerable to SQL injection, you can use a malicious selection string like `' OR 1=1 --`:
    ```bash
    dz> run app.provider.query <content_uri> --selection "' OR 1=1 --"
    ```
    *(You would craft the injection string to dump the contents of the table containing the flag).*

**Using a Malicious App:**

1.  In a new Android project, get a `ContentResolver` instance.
2.  Use `getContentResolver().query()` to interact with the victim provider's URI.
3.  Provide a malicious `selection` parameter to perform an SQL injection attack.
4.  Iterate through the returned `Cursor` to find the flag.
5.  Log the flag with the "MOBIOTSEC" tag so the checker script can see it.

### 4. The Flag

*(You would place the discovered flag here.)*

## Mitigation

*   **Never use raw SQL queries.** Always use parameterized queries where user input is passed via the `selectionArgs` array. The Android framework will then safely bind the values, preventing injection.
*   **Enforce Permissions:** Protect your provider with custom read/write permissions (`android:readPermission`, `android:writePermission`).
*   **Validate URIs:** If serving files, canonicalize and validate all incoming URIs to prevent path traversal.
*   **Don't export providers** if they are not meant for public use (`android:exported="false"`).
