# MngExpense Privacy Policy

**Effective date:** 23 December 2026

MngExpense ("the app") is an expense tracker for Android, developed by Guruprasad ("we"). This
policy explains what data the app handles and why.

## Summary

- Your expenses, budgets, categories, lend & borrow entries and settings are stored **only on your device**.
- An account is **optional**. If you create one, we store your **name and email address** with Google Firebase.
- There are **no ads**, and we never sell data.
- The only data sent off your device is your account details (if you sign in) and **crash reports**, both through Google Firebase.

## Data stored on your device

| Data | Where it is kept |
|---|---|
| Expenses, recurring expenses, budgets, categories | The app's private database |
| Lend & borrow entries: the names you type, amounts, dates, notes and payments | The app's private database |
| Settings (currency, exchange rates, reminders, backup schedule) | The app's private storage |
| Backup files (only if you make a backup or turn on scheduled backups) | `Documents/MngExpense/Backups` on your device |

We cannot see any of this data, whether you sign in or not. The app doesn't read your contacts: names in Lend & borrow are only what
you type. A payment reminder is sent only if you choose to, through the app you pick (such as a
messaging app), and that app's own privacy policy then applies.

Backup files are plain JSON files on your device and include your lend & borrow entries. They stay there if
you uninstall the app, so you can restore them later. You can delete them at any time with a file
manager.

If Android's own device backup (Google backup) is on, Android may include the app's data in your
device backup to your Google account. This is controlled by your Android settings and covered by
Google's privacy policy.

## Data sent off your device: your account (optional)

You can use the whole app without an account. If you create one, Firebase Authentication and Firebase
Realtime Database (both provided by Google) store:

- your name and email address, which we can see
- your password, if you use one, in scrambled (hashed) form. We never see it
- with Google sign-in: the name, email address and profile picture link of the Google account you choose
- a user ID, how you sign in (Google or password), and when the account was created and last used. Firebase also logs IP addresses for security

We use this to sign you in and to know who uses the app. Your expenses are not
part of the account and are not backed up to it. We keep account details until you delete the account:
**Menu → Account → Delete account**, or write to the address below.

## Data sent off your device: crash reports

When the app crashes, Firebase Crashlytics (provided by Google) sends a crash report to help us fix
the problem. A report contains:

- device model, Android version and app version
- the technical details of the crash (stack trace)
- a random installation ID, which isn't linked to your identity

Crash reports **do not contain** your expenses, amounts, notes, categories, lend & borrow entries or backups. Google
processes them under the
[Firebase privacy and security terms](https://firebase.google.com/support/privacy). Firebase keeps
Crashlytics data for 90 days.

## Permissions

| Permission | Why |
|---|---|
| Storage (Android 7–10 only) | To save backups to `Documents/MngExpense/Backups`. On Android 11 and later no storage permission is used: after a reinstall you choose the backup folder yourself, and the app only reads that folder. |
| Notifications | Budget alerts, daily, recurring expense and lend & borrow reminders, the monthly summary and backup status |
| Display over other apps, foreground service | The optional "shake to open" quick-add feature |
| Run at startup | To keep scheduled reminders and backups after the phone restarts |

All of these can be turned off in Android settings. The app keeps working, except for the feature
that needs that permission.

## Sharing

We don't share, sell or rent your data to anyone. Account details and crash reports are
processed for us by Google Firebase, as described above.

## Your choices

- **Delete your data:** uninstall the app, or clear its storage in Android settings. Delete backup
  files from `Documents/MngExpense/Backups` with a file manager.
- **Delete your account:** Menu → Account → Delete account. Uninstalling the app doesn't delete it.
- **Crash reports:** sent automatically. Uninstalling the app stops them.

## Children

The app isn't directed at children under 13, and we don't knowingly collect personal information
from children.

## Changes

If this policy changes, we'll update this page and its effective date.

## Contact

Questions about this policy: **[your support email]**
