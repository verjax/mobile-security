# Mobile Security CTF Challenges

This repository contains a collection of Capture The Flag (CTF) challenges from my Master's course in Cybersecurity. Each directory represents a specific challenge and includes a detailed walkthrough of the solution, the tools used, and an explanation of the underlying vulnerability and its mitigation.

## CTF Challenges

Each solution is a small "malicious" Android app that attacks a provided victim app. The proof is the `MOBIOTSEC` logcat output captured by the course checker script in each folder.

| Challenge | Vulnerability | Technique used | Result in saved log |
|---|---|---|---|
| [Filehasher (attempt 1)](./filehasher-1/) | Sensitive work sent to an implicit intent | Register for `HASHFILE` and return a SHA-256 | No flag (activity never ran) |
| [Filehasher (working)](./filehasher-2/) | Same | Same, fixed handler activity | Flag captured |
| [Amazing Parcel](./amazing-parcel/) | Intent redirection through a `Parcelable` (confused deputy) | Craft an `AmazingPackage` that makes the victim open its non-exported `SecretActivity` | Secret activity reached; no flag logged |
| [Joke Provider](./jokeprovider/) | Readable `ContentProvider` | Dump the `joke` table and join the rows by author `elosiouk` | Flag captured |
| [Just Listen](./justlisten/) | Secret sent in an implicit broadcast, encrypted with a hard-coded key | Runtime receiver plus AES/ECB decryption with the recovered key | Flag captured |
| [No Jumpstarts](./nojumpstarts/) | RSA signing key hard-coded in the APK, exported internal activities | Forge `authmsg`/`authsign` and jump straight to activity `C` | Not proven by the saved log |

## Additional Resources

*   [**SecuriLearn AI Study Repo**](./securilearn-ai-study-repo/): An AI-generated Android project used for studying secure development practices.
