# InternHub - Internship Portal Android App

InternHub is a modern Android application designed to bridge the gap between students and internship opportunities. Built using Jetpack Compose and following modern Android development practices, it provides a seamless experience for searching, applying, and managing internship applications.

## 🚀 Features

### For Students:
*   **User Authentication:** Secure signup and login system (integrated with SQLite/Firebase).
*   **Internship Discovery:** Browse a wide range of internships across various categories (Tech, Design, Marketing, Finance, etc.).
*   **Advanced Search:** Filter internships by title, company, or location.
*   **Job Details:** In-depth information about roles, responsibilities, skills required, and benefits.
*   **One-Tap Application:** Apply to your dream internships directly through the app.
*   **Bookmark & Save:** Save interesting opportunities for later.
*   **My Jobs:** Track the status of your applications (Applied, Interviewing, etc.).
*   **Notifications:** Stay updated with application status changes and new opportunities.

### For Admins:
*   **Dashboard:** Overview of platform statistics.
*   **Job Management:** Add, update, or delete internship listings.
*   **User Management:** Oversee registered users.
*   **Application Tracking:** Manage and review student applications.

## 🛠 Tech Stack

*   **Language:** [Kotlin](https://kotlinlang.org/)
*   **UI Framework:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Local Database:** [Room (SQLite)](https://developer.android.com/training/data-storage/room)
*   **Backend:** [Firebase](https://firebase.google.com/) (Authentication, Firestore, Analytics)
*   **Navigation:** [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)
*   **Image Loading:** Coil (Integrated)
*   **Dependency Management:** Gradle Kotlin DSL & Version Catalogs

## 📦 Installation & Setup

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/YOUR_USERNAME/INTERNSHIPPORTAL.git
    ```
2.  **Open in Android Studio:**
    Open the project using the latest version of Android Studio (Hedgehog or newer recommended).
3.  **Firebase Configuration:**
    *   Create a project in the [Firebase Console](https://console.firebase.google.com/).
    *   Add an Android app with the package name `com.example.internshipportal`.
    *   Download the `google-services.json` file and place it in the `app/` directory of the project.
    *   Enable **Email/Password** authentication in Firebase.
    *   Enable **Cloud Firestore** and set up your rules.
4.  **Sync Project:**
    Click on "Sync Project with Gradle Files" and wait for dependencies to download.
5.  **Run the App:**
    Select an emulator or physical device and click the "Run" button.

## 🔐 Admin Access

To access the admin dashboard, use the following default credentials:
*   **Email:** `admin@internhub.com`
*   **Password:** `Admin@123`

## 📂 Project Structure

*   `data/`: Contains Room database configurations, DAOs, Entities, and Repository.
*   `ui/`: Contains all Compose screens, components, and theme definitions.
*   `viewmodel/`: Contains ViewModels for managing UI state and business logic.
*   `navigation/`: Defines the navigation graph and screen routes.

---
Developed with ❤️ for the Internship Portal Project.
