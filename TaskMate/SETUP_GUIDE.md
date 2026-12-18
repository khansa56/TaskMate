# TaskMate - Setup Guide

## 1. Firebase (about 10 minutes)
1. Open https://console.firebase.google.com and click **Add project**.
2. Add an **Android app** with package name `com.studenttask.manager`.
3. Download `google-services.json` and put it inside the `app/` folder.
4. **Authentication > Sign-in method**: enable **Email/Password**.
5. **Firestore Database > Create database** (production mode).
6. **Firestore > Rules**: paste the contents of `firestore.rules` and click **Publish**.

The project will not build until step 3 is done.

## 2. Run
1. Android Studio (Ladybug 2024.2 or newer) > **Open** > select the `TaskMate` folder.
2. Wait for Gradle Sync (internet needed the first time). Use JDK 17 or 21.
3. Choose an emulator or phone (Android 7.0+) and press **Run**.

## 3. APK
**Build > Build App Bundle(s) / APK(s) > Build APK(s)**
Output: `app/build/outputs/apk/debug/app-debug.apk`

(Alternative: push the project, including google-services.json, to a private GitHub
repository; the included workflow builds the APK under the Actions tab.)

## 4. Test before the demo
| # | Test | Expected |
|---|------|----------|
| 1 | Sign up, log out, log in | Dashboard opens |
| 2 | Wrong password | Error message |
| 3 | Add assignment | Appears in list and in Firebase console |
| 4 | Edit, change status, delete | List and counts update |
| 5 | Search and filter chips | Correct items shown |
| 6 | Add a deadline 1 hour ahead, allow notifications | Reminder arrives shortly (Android may delay it) |
| 7 | Menu > Dark / light mode, restart app | Choice is remembered |
| 8 | Airplane mode, add an assignment, reconnect | Syncs to Firebase |
