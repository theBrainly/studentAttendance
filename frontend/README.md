# IERT Attendance Management System - Android App

A modern Android application built with Jetpack Compose for managing student attendance at IERT College, CSE(A2) Department.

## Features

### ✅ Core Functionality
- **Student Management**: Add, view, edit, and delete students
- **Attendance Marking**: Mark present/absent for daily attendance
- **Report Generation**: Generate PDF reports for attendance tracking
- **Search & Filter**: Quick search functionality across all screens

### ✅ Modern UI/UX
- **Material Design 3**: Modern, responsive design
- **Bottom Navigation**: Intuitive navigation between features
- **Real-time Updates**: Live attendance statistics and data
- **Color-coded Data**: Visual indicators for attendance percentages

## Technical Stack

- **Framework**: Android Jetpack Compose
- **Architecture**: MVVM with Clean Architecture
- **Networking**: Retrofit2 with Kotlinx Serialization
- **State Management**: StateFlow and Compose State
- **Language**: Kotlin

## Prerequisites

1. **Android Studio** (latest version)
2. **Android SDK** (API level 24+)
3. **Backend Server**: Node.js attendance management API

## Setup Instructions

### 1. Clone and Open Project
1. Open the project in Android Studio
2. Wait for Gradle sync to complete

### 2. Configure Backend Connection
1. Open `app/src/main/java/com/example/app/data/network/NetworkConstants.kt`
2. Update the `BASE_URL` with your backend server IP:
   ```kotlin
   const val BASE_URL = "http://YOUR_IP_ADDRESS:8000/"
   ```

### 3. Network Configuration Options
- **Android Emulator**: Use `http://10.0.2.2:8000/`
- **Physical Device**: Use your computer's actual IP address
- **Same WiFi Network**: Find your IP using `ipconfig` (Windows) or `ifconfig` (Mac/Linux)

### 4. Build and Run
1. Connect your Android device or start an emulator
2. Click "Run" in Android Studio
3. The app will install and launch automatically

## Backend Integration

This app connects to a Node.js backend with the following endpoints:

- `GET /get` - Fetch all students
- `POST /add` - Add new students
- `PUT /update` - Update attendance
- `DELETE /delete` - Delete students
- `POST /genPdf` - Generate attendance PDF
- `POST /percentPdf` - Generate percentage PDF

## App Structure

```
📱 IERT Attendance App
├── 🏠 Home Screen - Dashboard with statistics
├── 👥 Students - Manage student records
├── 📝 Attendance - Mark daily attendance
└── 📊 Reports - Generate and view reports
```

## Key Features

### Student Management
- Add single or multiple students
- Search by name or roll number
- Edit student information
- Delete with confirmation

### Attendance Tracking
- Mark present/absent for each student
- Bulk actions (mark all present/absent)
- Real-time attendance statistics
- Date-wise attendance recording

### Report Generation
- Daily attendance reports
- Detention list (students below 75% attendance)
- Custom percentage reports
- PDF generation and viewing

## Troubleshooting

### Network Issues
1. Ensure backend server is running
2. Check IP address in NetworkConstants.kt
3. Verify device and server are on same network
4. Check firewall settings

### Build Issues
1. Clean and rebuild project
2. Invalidate caches and restart Android Studio
3. Check Gradle sync logs

## Development Notes

- Minimum SDK: API 24 (Android 7.0)
- Target SDK: API 36
- Compile SDK: API 36
- HTTP traffic allowed for development

## Contributing

This project follows clean architecture principles with proper separation of concerns. When contributing:

1. Follow existing code style
2. Add proper error handling
3. Update tests if needed
4. Document any new features

## License

This project is developed for educational purposes at IERT College.