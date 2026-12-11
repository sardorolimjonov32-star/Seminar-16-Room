# Seminar 15 — Room Persistence

A Kotlin Android application demonstrating a local notes database with Room, Kotlin Flow and Jetpack Compose.

## Requirements
- Android Studio (recent stable version)
- JDK 17
- Android SDK 35
- Internet access for the first Gradle sync

## Open and run
1. Extract this ZIP.
2. Open the `Seminar-15-Room` folder in Android Studio.
3. Allow Gradle sync to finish.
4. Create or select an Android emulator (API 26 or newer).
5. Press **Run**.

The project uses Kotlin DSL, KSP, Room 2.6.1, Coroutines and Compose Material 3.

## Included
- `Notebook`, `Note`, `Tag` and many-to-many cross-reference entities.
- DAO methods for insert, update, delete, search, count, ordering and relations.
- `Instant`, JSON string-list and enum type converters.
- Room database singleton and a sample 1-to-2 migration.
- Repository validation, ViewModel state, debounced search and sorting.
- Compose notes screen with add, search and delete.
- JVM validation tests and sample in-memory Room instrumented tests.

## Important notes
This is a working project foundation for the practical assignment, not proof that all 30 questions have been executed. The assignment asks for observations that only Android Studio/emulator can produce: generated KSP output, Database Inspector screenshots, exact compiler/runtime errors, query plans, migration-helper results and test logs. Record those real observations in `NOTES.md` after running the project.

The database starts with version 2 and includes a sample `MIGRATION_1_2`. A real migration test requires the version-1 schema JSON and a version-1 database fixture. Generate and commit schema exports from your own Gradle build before treating the migration as verified.
