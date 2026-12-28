# StudySync 📚

**StudySync** is a native Android application built in Java for Peer-to-Peer (P2P) student learning, tutoring, and academic collaboration. It enables students to share knowledge, offer peer-teaching sessions, search for tutors by subject or topic, send connection requests, and manage requests in real time.

---

## 🌟 Key Features

* 🔐 **User Authentication & Authorization**
  * Secure sign-up and log-in with form validation.
  * Cryptographic **SHA-256** password hashing for secure local storage.
  * Persistent session management using `SharedPreferences`.

* 📝 **Peer Teaching Posts ("Offer to Teach")**
  * Create detailed teaching posts specifying subject, specific topics, availability (days/times), description, and teaching mode (*Online*, *In-Person*, or *Hybrid*).
  * Manage and deactivate personal teaching posts anytime.

* 🔍 **Find Peer Teachers**
  * Browse active teaching posts from peer students.
  * Dynamic real-time search filtering by subject, topic, or teacher name.

* 📩 **Learning Request Workflow**
  * Send learning requests to peer teachers directly from teaching posts.
  * Receive and review incoming requests with **Accept** / **Reject** options.
  * View sent requests status (*Pending*, *Accepted*, *Rejected*) and access contact information of accepted tutors.

* 👤 **Profile Management**
  * View and update student name, email address, and account password.

* 🌱 **Automatic Sample Data Seeding**
  * Automatically populates initial sample teaching posts on a fresh database initialization for immediate testing.

---

## 🛠️ Technology Stack & Architecture

### Tech Stack
* **Language:** Java (JDK 11 compatibility)
* **Minimum SDK:** 24 (Android 7.0 Nougat)
* **Target & Compile SDK:** 37
* **Build System:** Gradle (Kotlin DSL `build.gradle.kts`) with Version Catalog (`gradle/libs.versions.toml`)
* **Android Gradle Plugin (AGP):** 9.5.1
* **UI Framework:** Material Design Components (`com.google.android.material`), AppCompat, ConstraintLayout, RecyclerView
* **Local Persistence:** Android SQLite Database (`SQLiteOpenHelper`)
* **Session & Utilities:** `SharedPreferences`, `MessageDigest` SHA-256 Hashing
* **Testing:** JUnit 4, Espresso, AndroidX Test JUnit Extension

### Architecture Overview
StudySync follows a **Layered MVC/Modular Architecture**:

```
com.example.studysync
 ├── MainActivity.java               (Launcher & Session Router)
 ├── adapter/                        (RecyclerView Adapters)
 │    ├── FindTeachersAdapter.java
 │    ├── MyPostsAdapter.java
 │    ├── ReceivedRequestsAdapter.java
 │    └── SentRequestsAdapter.java
 ├── database/                       (Data Access Layer)
 │    └── DatabaseHelper.java        (SQLite OpenHelper Singleton)
 ├── model/                          (Domain Models / POJOs)
 │    ├── Student.java
 │    ├── TeachingPost.java
 │    └── LearningRequest.java
 ├── ui/                             (Presentation Layer / Activities)
 │    ├── auth/                      (LoginActivity, RegisterActivity)
 │    ├── home/                      (HomeActivity)
 │    ├── post/                      (CreatePostActivity, FindTeachersActivity, MyPostsActivity)
 │    ├── profile/                   (ProfileActivity)
 │    └── request/                   (ReceivedRequestsActivity, SentRequestsActivity)
 └── util/                           (Security & Utilities)
      ├── PasswordUtils.java         (SHA-256 Hashing)
      └── SessionManager.java        (SharedPreferences Session Manager)
```

---

## 🗄️ Database Schema

The SQLite database (`studysync.db`) consists of three normalized tables with active **Foreign Key constraints**:

1. **`Students`**
   * `student_id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   * `name` (TEXT NOT NULL)
   * `email` (TEXT UNIQUE NOT NULL)
   * `password_hash` (TEXT NOT NULL)

2. **`TeachingPosts`**
   * `post_id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   * `student_id` (INTEGER NOT NULL, FK $\rightarrow$ `Students.student_id`)
   * `subject` (TEXT NOT NULL)
   * `topics` (TEXT NOT NULL)
   * `description` (TEXT)
   * `available_days` (TEXT NOT NULL)
   * `available_times` (TEXT NOT NULL)
   * `teaching_mode` (TEXT NOT NULL)
   * `created_at` (TIMESTAMP DEFAULT CURRENT_TIMESTAMP)
   * `is_active` (INTEGER DEFAULT 1)

3. **`LearningRequests`**
   * `request_id` (INTEGER PRIMARY KEY AUTOINCREMENT)
   * `post_id` (INTEGER NOT NULL, FK $\rightarrow$ `TeachingPosts.post_id`)
   * `requester_id` (INTEGER NOT NULL, FK $\rightarrow$ `Students.student_id`)
   * `status` (TEXT DEFAULT 'Pending' — *Pending*, *Accepted*, *Rejected*)
   * `created_at` (TIMESTAMP DEFAULT CURRENT_TIMESTAMP)

---

## 🚀 Getting Started & Installation

### Prerequisites
* **Android Studio** (Ladybug or newer recommended)
* **JDK 11** or higher
* Android Emulator or physical device running **Android 7.0 (API level 24)** or higher

### Steps to Run
1. **Clone or Open Project:**
   Open Android Studio and select **Open** $\rightarrow$ Navigate to the `StudySync` project directory.
2. **Gradle Sync:**
   Allow Android Studio to sync the Gradle project files automatically.
3. **Run Application:**
   * Select the `:app` run configuration.
   * Choose your connected device or emulator.
   * Click **Run** (`Shift + F10` / `Control + R`).

---

## 🧪 Testing

Unit tests and logic tests are located under `app/src/test/java/com/example/studysync/`:
* `PasswordUtilsTest.java`: Verifies SHA-256 hashing and password verification logic.
* `StudySyncDatabaseLogicTest.java`: Verifies database helper logic.

Run unit tests via Gradle:
```bash
./gradlew test
```

---

## 📄 License
This project is open-source and intended for educational and academic collaboration purposes.
