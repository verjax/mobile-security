# Challenge: Joke Provider

Course: Mobile Security (MOBIOTSEC challenges), University of Padua, 2024-25.

## The challenge

The victim app has a `ContentProvider` with authority `com.example.victimapp.MyProvider` and a `joke` table with `author` and `joke` columns. The flag is split into pieces stored as the jokes whose author is `elosiouk`, hidden among random rows.

## Solution

[`MainActivity.java`](app/src/main/java/com/example/myapplication/MainActivity.java):
1. Queries `content://com.example.victimapp.MyProvider/joke` with projection `{ "author", "joke" }` and no selection, so it gets every row.
2. Logs every row, and appends `joke` to a `StringBuilder` when `author.equals("elosiouk")`.
3. Logs the concatenated result as `Flag: …`.

Before querying, the app also logs its own signing certificate's `hashCode()` (`GET_SIGNING_CERTIFICATES`). The source doesn't say why; see open questions.

The folder also holds `victim-signed.apk.idsig`, an APK Signature Scheme v4 file that `apksigner` produces when it signs an APK. It suggests the victim APK was re-signed locally.

## Evidence

[`jokeprovider_logs.txt`](jokeprovider_logs.txt) has 149 lines. Excerpt:

```
09-22 15:59:25.607 I MOBIOTSEC: Signature hashcode malicious: -277588092
09-22 15:59:25.608 I MOBIOTSEC: Cursor Query Start
09-22 15:59:25.630 I MOBIOTSEC: Cursor Query Done
09-22 15:59:25.631 I MOBIOTSEC: Author: 0NoHtE
09-22 15:59:25.631 I MOBIOTSEC: Joke: mgSehB
...
09-22 15:59:25.651 I MOBIOTSEC: Author: elosiouk
...
09-22 15:59:25.658 I MOBIOTSEC: Flag: FLAG{Homo_faber_fortunae_suae}
```

## Flag

`FLAG{Homo_faber_fortunae_suae}`

## Mitigation (victim side)

- Set `android:exported="false"` on providers that don't need to be shared. If one must be shared, require a `signature`-level `readPermission`.
- Don't store secrets in a shared table where filtering by author is the only "protection". Anyone who can query the table can read every row.

## Detection note

ContentProvider reads leave no trace by default. A provider that serves sensitive data should log or rate-limit `query()` calls by `Binder.getCallingUid()`. A single full-table dump by an unfamiliar UID is the signal.

## Open questions

- Was the victim's provider protected by a signature permission, and is that why the victim was re-signed (`victim-signed.apk.idsig`) and the signature hash logged? Or did the query work without that?
