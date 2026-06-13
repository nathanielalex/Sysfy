# Sysfy — Custom Offline Quizzes Made Easy

Sysfy is an Android application designed to help you create, customize, and practice multiple-choice quizzes anytime, anywhere. Built to work **completely offline**, Sysfy ensures your learning material is always accessible—no internet connection required.

Whether you're studying for an exam, memorizing facts, or creating trivia games for friends, Sysfy puts you in control of your learning experience.

---

## Key Features

- **Create Your Own Quizzes**: Easily build custom quizzes tailored to your study topics.
- **Add Multiple-Choice Questions**: Add questions, set custom answer options, and select the correct answer.
- **Interactive Practice**: Take your quizzes with a clean, fluid interface designed for focus.
- **Real-Time Score Tracking**: Get immediate feedback on your results as soon as you finish a quiz.
- **100% Offline & Private**: All quiz data is saved locally on your phone. No logins, no servers, and no data tracking.

---

## Technical Stack & Architecture

Sysfy is designed using **Clean Architecture** principles and follows the **MVVM (Model-View-ViewModel)** architectural pattern.

```mermaid
graph TD
    UI[Jetpack Compose UI Screen] -->|Consumes State/Triggers Events| VM[ViewModel]
    VM -->|Calls Functions / Receives Flows| Repo[QuizRepository]
    Repo -->|Queries/Updates Data| DAO[QuizDao]
    DAO -->|Reads/Writes Entities| DB[(Room Database / SQLite)]
```

---

## How to Get Sysfy on Your Android Phone

Since Sysfy is an open-source project, you can load it directly onto your Android device. Follow these simple steps to install the app:

### Prerequisites
1. An Android phone running **Android 13.0 (API 33) or higher**.
2. A USB cable to connect your phone to your computer.

### Step 1: Prepare Your Android Phone
Before you can install the app, you need to enable Developer Mode on your phone:
1. Open your phone's **Settings**.
2. Go to **About Phone** (usually at the bottom) and find the **Build Number**.
3. Tap **Build Number** 7 times until you see a message saying "You are now a developer!"
4. Go back to the main Settings menu, search for **Developer Options**, and toggle **USB Debugging** to **On**.

### Step 2: Install Android Studio
1. Download and install [Android Studio](https://developer.android.com/studio) (it's free) on your computer.

### Step 3: Clone and Open the Project
1. Download this repository as a ZIP file (click the green **Code** button at the top right of this page, then **Download ZIP**) and extract it on your computer. Alternatively, clone it using Git:
   ```bash
   git clone https://github.com/nathanielalex/Sysfy.git
   ```
2. Launch Android Studio, select **Open**, and navigate to the folder where you extracted the project.
3. Wait for Android Studio to finish setting up the project (you'll see a progress bar at the bottom right).

### Step 4: Run the App on Your Phone
1. Connect your Android phone to your computer using a USB cable.
2. In Android Studio, look at the top toolbar. You should see a dropdown menu containing your phone's name. Select your phone.
3. Click the green **Run** button (play icon next to the device dropdown) or press `Shift + F10` on your keyboard.
4. Android Studio will build the app and install it directly on your phone. Unlock your phone and accept any permissions if prompted.

Once installed, you can disconnect your phone from the computer and open Sysfy from your app drawer like any other app!
