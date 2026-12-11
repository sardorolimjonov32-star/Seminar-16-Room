# Seminar 15 — Notes and Theory Answers

> Fill the observation sections after running Android Studio. Do not invent build output, screenshots, query plans or test results.

## Theoretical questions

### Q1 — Room's three building blocks
- **Entity:** a Kotlin class that describes a table and its columns.
- **DAO:** an interface that contains database operations such as inserts, updates and SQL queries.
- **Database:** the RoomDatabase class that connects entities and DAOs and provides the database instance.
Room checks SQL queries against the known schema during compilation, checks whether query results can be mapped to the declared return type, and generates DAO implementation code. It also checks entity definitions and supported column types. If a column name in `@Query` is misspelled, the build reports the invalid column before the app is run; that is what compile-time verification means.

### Q7 — DAO return types and threads
- A `suspend` DAO query is a one-shot operation. Room runs the database work away from the UI thread, so it can be called from a coroutine launched by the UI.
- A `Flow` query is observable and emits updated query results when the relevant table changes. It does not need `suspend` because it returns a stream rather than waiting for one result.
- A `LiveData` query is also observable and lifecycle-aware; Room manages query execution and updates.
- A blocking DAO method is synchronous. It must not run on the main thread; Room normally throws an `IllegalStateException` for a main-thread database query.
Room tracks tables read by observable queries. When a write changes one of those tables, its invalidation mechanism schedules the query again and sends the new result to collectors/observers.

### Q13 — stateIn and Compose collection
`stateIn` converts a Flow into a hot `StateFlow` that keeps the latest value. Its first argument is the scope that owns the sharing coroutine, the second controls when upstream collection starts and stops, and the third is the initial value. `WhileSubscribed(5_000)` keeps upstream collection alive for five seconds after the last collector disappears. During a short configuration change such as rotation, the new screen can subscribe before the timeout and avoid restarting the upstream flow. When the app stays in the background longer, collection can stop and resume when the screen returns. `Eagerly` starts collection immediately and keeps it active for the lifetime of the scope. `collectAsState()` collects without lifecycle awareness; `collectAsStateWithLifecycle()` starts and stops collection according to the Android lifecycle, which is generally preferable for screens.

### Q17 — Foreign-key delete actions
- `CASCADE`: deleting the parent also deletes its child rows.
- `RESTRICT`: prevents deleting the parent while child rows still refer to it.
- `SET_NULL`: sets the child foreign-key column to NULL when the parent is deleted; the child column must allow NULL.
- `NO_ACTION`: does not automatically modify child rows; the foreign-key constraint is checked according to SQLite's constraint timing, so an invalid relationship causes the operation to fail.
SQLite foreign-key enforcement must be enabled for constraints to be applied. Room enables foreign-key support for its database connections. A missing-index warning on the child foreign-key column means SQLite may need to scan the child table when checking or cascading a parent change; adding an index makes those checks more efficient.

### Q22 — schema versions and migrations
Room stores a schema identity hash in the database and compares it with the schema expected by the installed app. The database version also tells Room which schema version is present and which migration path is required. `exportSchema = true` writes JSON descriptions of schema versions so changes can be reviewed and migrations tested. When a schema changes, the app can provide a manual `Migration` with SQL, use `@AutoMigration` for supported automatic changes, or call `fallbackToDestructiveMigration()` to delete and recreate the database when no migration path exists. Destructive fallback is suitable only for disposable development/debug data; in production it can erase a user's saved information.

## Hands-on observation log

For each question, add your actual result, screenshot or terminal output here.

| Question | What to record after running it |
|---|---|
| Q2 | KSP generated paths; copy one generated insert method; compare KSP and KAPT. |
| Q3 | Database Inspector screenshot showing columns, index and ignored `isSelected`. |
| Q4 | Insert/update/delete return values; missing-row update; duplicate-key exception. |
| Q5 | Exact compiler errors for invalid column, unmappable return type and unsupported field. |
| Q6 | Results for Latin/Cyrillic search and observed LIKE case behavior. |
| Q8 | Main-thread exception; debug-only allowMainThreadQueries result; suspend call result. |
| Q9 | Converter round trips for empty list, comma, quote and null Instant. |
| Q10 | Duplicate embedded-column error and prefixed column names. |
| Q11 | ViewModel hashCode before/after rotation with and without factory. |
| Q12 | `runTest` results for blank, trimmed and overlong titles. |
| Q14 | SQL callback logs and query counts with/without debounce. |
| Q15 | Sorting test output for five fake notes. |
| Q16 | Relation query output and transaction behavior. |
| Q18–20 | Foreign-key exception types, cascade behavior, REPLACE vs UPSERT results. |
| Q21 | EXPLAIN QUERY PLAN output and timings before/after index. |
| Q23–25 | Exported schema JSON diffs and MigrationTestHelper results. |
| Q26–29 | DAO, Flow/Turbine, ViewModel and offline-cache test output. |
| Q30 | App screenshots, ER diagram, migrations and complete test report. |

## Current implementation checklist
- [x] Room entities, DAO and database
- [x] Type converters
- [x] Notebook-to-notes and note-to-tags relations
- [x] Repository and ViewModel
- [x] Debounced search and sort modes
- [x] Compose list/add/delete screen
- [x] Sample JVM validation tests
- [x] Sample in-memory Room tests
- [ ] Run Gradle sync and build in Android Studio
- [ ] Run on emulator and capture Database Inspector
- [ ] Generate and commit schema JSON files
- [ ] Complete migration and all requested instrumented tests
- [ ] Add real screenshots, logs and query-plan measurements
