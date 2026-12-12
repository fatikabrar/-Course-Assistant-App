# Course Assistant

Android app for managing courses, attendance and marks.

## Features (Assignment 3)
- **Adapter:** CoursesAdapter (ArrayAdapter) shows courses in a ListView
- **Options menu:** Refresh and Sort by name (toolbar)
- **Popup menu:** Open and Delete on each course card
- **Context menu:** long-press a course for Open and Delete
- **Tabs:** COURSES and CLOUD COURSES (TabLayout)
- **Navigation drawer:** Home, Similarity check, Request backup, Contact us, Help and feedback, Logout
- Assignment 2 features (login, attendance, marks) still work

## Data source
- SQLite (DatabaseHelper) stores courses and students
- New courses are also pushed to Firebase Realtime Database (shown in the Cloud tab)
- "Backup All Data" writes a full copy to Cloud Firestore

## Navigation flow
Login -> Courses list -> (tap card) Course screen -> Attendance / Student Details / Contact.
Drawer: Backup, Similarity check, Help, Logout. FAB adds a new course.