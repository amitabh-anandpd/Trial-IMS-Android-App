# TrialIMS (Android)

Android client application for the Trial Institute Management System.

## Scope Covered

This project is implemented within the assignment scope:

- Authentication: signup, login, session persistence
- Role-based access: admin and student flows
- Student module: home, results, attendance view with filters
- Admin module: dashboard, users, exam management, attendance management
- Reports module: request reports and view requested reports
- API-driven data flow using backend REST endpoints

## Tech Stack

- Java (Android)
- Android SDK 35
- Retrofit + Gson
- OkHttp (interceptors, cookie/session handling)
- Material Components

## Project Structure

- app module: Android application code and resources
- gradle files: build configuration and dependency versions
- docs: delivery/stability checklist documentation

## Prerequisites

- Android Studio (latest stable recommended)
- JDK 11
- Android SDK Platform 35
- Internet access to reach backend API

## Configuration

Backend base URL is configured in [app/build.gradle](app/build.gradle):

```gradle
buildConfigField "String","API_BASE_URL", "\"https://devbansal.pythonanywhere.com/\""
```

If your backend URL is different, update this field and rebuild.

## Build and Run

From project root:

```powershell
.\gradlew.bat assembleDebug
```

Install and run from Android Studio on an emulator or physical device.

## Testing

```powershell
.\gradlew.bat testDebugUnitTest
```

## Main Screens

- Authentication: Login, Signup
- Student: Home, Results, Attendance, Profile
- Admin: Dashboard, Exams, Attendance, Users, Profile
- Shared: Reports, Profile Edit

## Notes

- This app requires backend API availability to load and submit data.
- Internet permission is enabled in [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml).
