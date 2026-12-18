<div align="center">

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=700&size=34&pause=900&color=6C63FF&center=true&vCenter=true&width=700&lines=Welcome+to+TaskMate;Plan+Smart.+Stay+Organized.;Your+Deadlines%2C+Under+Control." alt="Animated TaskMate heading" />

<p><b>A smarter way to organize assignments, track progress, and stay ahead of deadlines.</b></p>

<img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
<img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge&logo=java&logoColor=white" alt="Java"/>
<img src="https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase"/>
<img src="https://img.shields.io/badge/Min%20SDK-24-blue?style=for-the-badge" alt="Minimum SDK 24"/>

<br/>

### ✨ Make every deadline feel manageable.

</div>

---

## 📱 About TaskMate

**TaskMate** is an Android assignment and task manager built to help students keep their academic work organized. Add assignments, set due dates, follow their progress, and receive reminders — all from one simple dashboard.

## 🚀 Features

| Feature | What it does |
|---|---|
| 🔐 **Authentication** | Sign up and log in with Firebase Authentication |
| 📊 **Smart dashboard** | View total, pending, in-progress, completed, and overdue assignments |
| ➕ **Assignment management** | Create, edit, update, and delete assignments |
| 🔎 **Search & filters** | Find assignments and filter by status or overdue tasks |
| 🔔 **Deadline reminders** | Schedule local notifications before upcoming deadlines |
| ☁️ **Cloud sync** | Store and sync each user's assignments with Cloud Firestore |
| 🌙 **Dark & light mode** | Switch themes and keep your preferred appearance |
| 💡 **Daily inspiration** | Load a motivational quote, with a fallback when offline |

## 🧰 Tech Stack

- **Language:** Java
- **Platform:** Android
- **UI:** XML, Material Components, RecyclerView, AndroidX
- **Backend:** Firebase Authentication & Cloud Firestore
- **Background work:** WorkManager
- **Quote API:** DummyJSON Quotes
- **Build system:** Gradle

## 🗂️ Project Structure

```text
TaskMate/
├── app/
│   └── src/main/
│       ├── java/com/studenttask/manager/
│       │   ├── adapter/       # Assignment list adapter
│       │   ├── data/          # Firestore repository & quote service
│       │   ├── model/         # Assignment model
│       │   ├── notify/        # Deadline reminder scheduling
│       │   ├── ui/            # Login, signup, dashboard & task screens
│       │   └── util/          # Date and theme helpers
│       ├── res/               # Layouts, icons, colors & themes
│       └── AndroidManifest.xml
├── firestore.rules
├── SETUP_GUIDE.md
└── README.md
```

## ⚙️ Getting Started

### Requirements

- Android Studio **Ladybug (2024.2) or newer**
- JDK **17 or 21**
- Android device or emulator running **Android 7.0 (API 24) or newer**
- A Firebase project

### 1. Clone the project

```bash
git clone https://github.com/YOUR-USERNAME/TaskMate.git
cd TaskMate
```

### 2. Connect Firebase

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a project.
2. Register an Android app using this package name:

   `com.studenttask.manager`

3. Download `google-services.json` and place it inside the project's `app/` directory.
4. In **Authentication → Sign-in method**, enable **Email/Password**.
5. Create a **Cloud Firestore** database.
6. Publish the security rules from the included `firestore.rules` file.

> **Important:** The project requires `app/google-services.json`. Gradle sync/build will not complete until this Firebase configuration file is added.

### 3. Open and run

1. Open the `TaskMate` folder in Android Studio.
2. Allow Gradle to sync.
3. Select an emulator or connected Android device.
4. Press **Run ▶**.

### 4. Build an APK

In Android Studio, select:

**Build → Build App Bundle(s) / APK(s) → Build APK(s)**

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

For additional setup and demo checks, see [`SETUP_GUIDE.md`](SETUP_GUIDE.md).

## 🔐 Firestore Security

TaskMate's included Firestore rules restrict each signed-in user to their own assignment documents under:

```text
/users/{userId}/assignments/{assignmentId}
```

A user can read or write those documents only when the authenticated UID matches `{userId}`. Review and test your Firebase rules before deploying.

## 🧪 Suggested Demo Checklist

- [ ] Create an account and sign in
- [ ] Add an assignment with a due date
- [ ] Edit its details and change its status
- [ ] Search assignments and try the filter chips
- [ ] Check dashboard counts and progress
- [ ] Test a deadline reminder (allow notifications)
- [ ] Switch between dark and light themes
- [ ] Sign out and sign back in

## 🌟 What's Next?

Ideas for future improvements:

- Assignment categories and priority labels
- Calendar view for deadlines
- Attachments and notes for each assignment
- More dashboard insights

## 👩‍💻 Author

<div align="center">

### **Khansa Javeed**

*Designed and developed with 💜 and a passion for making student life more organized.*

<img src="https://img.shields.io/badge/Made%20with-💜-6C63FF?style=for-the-badge" alt="Made with love"/>

</div>

---

<div align="center">

**If TaskMate helps you stay organized, consider giving this project a ⭐**

*Stay focused. Keep learning. Get things done.*

</div>
