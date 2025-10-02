📖 About

ZePay is a simple, fast, and reliable Android app designed to track daily incomes and expenses, generate financial reports, and back up your data.
It is built with Kotlin, Jetpack Compose, Room, Hilt, and modern MVVM architecture.



✨ Features

📊 Financial Management – Track incoming goods, expenses, sent and taken money.

🗂 Initial Balance – Add starting balance for each day.

📑 Reports – View financial distribution in charts and tables.

💾 Backup & Restore – Export/Import data in JSON format.

🎨 Modern UI – Compose interface with Material 3 design.

🌙 Light/Dark Theme support.

⚡ Optimized Performance – Uses LazyColumn, ViewModel, and Repository pattern.



🏗 Project Structure

ZePay/
 ┣ 📂 data
 ┃ ┣ 📂 dao
 ┃ ┣ 📂 repository
 ┣ 📂 di
 ┣ 📂 navigation
 ┣ 📂 ui
 ┃ ┣ 📂 screens
 ┃ ┣ 📂 components
 ┣ 📂 theme
 ┣ 📂 utils
 ┣ 📂 viewmodel
 ┣ MainActivity.kt
 ┣ ZePayApplication.kt
 ┗ AndroidManifest.xml

👉 The flow follows DAO → Repository → ViewModel → UI

📸 Screenshots
<p align="center"> 
 <img src="app/src/docs/screenshots/splash.jpeg" width="220"/> 
 <img src="app/src/docs/screenshots/main.jpeg" width="220"/> 
 <img src="app/src/docs/screenshots/report.jpeg" width="220"/> 
 <img src="app/src/docs/screenshots/backup.jpeg" width="220"/> 
 
</p>
🚀 Technologies



Language: Kotlin

UI: Jetpack Compose, Material 3

Database: Room Database

Architecture: MVVM + Repository pattern

Dependency Injection: Hilt (Dagger)

Async: Kotlin Coroutines + Flow

Animation: Lottie JSON

Backup: Android Backup Service + Custom JSON Export



⚙️ Installation

Clone the repo:
git clone https://github.com/USERNAME/ZePay.git

Open in Android Studio

Run Gradle sync

Launch on emulator or physical device:
./gradlew installDebug
