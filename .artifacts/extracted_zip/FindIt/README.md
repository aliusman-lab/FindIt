# FindIt — Android Java starter project

## Stack
- Java + XML
- Kotlin Gradle DSL (`.gradle.kts`)
- RecyclerView with a custom adapter
- SQLite local database
- Android document picker for gallery photos
- Glide for image display

## Open in Android Studio
1. Extract this ZIP.
2. Android Studio → Open → select the `FindIt` folder (the folder containing `settings.gradle.kts`).
3. Allow Gradle sync and install any requested Android SDK platform.
4. Run the `app` configuration on an emulator or Android phone.

## Package
`com.alilab.findit`

## Important local-storage note
Items are stored only in the app's SQLite database on the current device. They are not visible on other students' phones. Selected photos are stored as persistent content URI references; do not delete the original gallery photo or revoke the app's access.

## Features included
- All / Lost / Found filters
- Search by title, location, or description
- Add a lost or found post with optional image
- Item details and click-to-dial contact
- Mark a post as resolved

This is a course/demo starter, not a production trust-and-safety platform. There is no authentication, moderation, cloud sync, or verified ownership workflow.
