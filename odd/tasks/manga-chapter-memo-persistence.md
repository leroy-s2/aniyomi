# Manga and Chapter Memo Persistence

- **File locator**: `odd/tasks/manga-chapter-memo-persistence.md`
- **Engram topic**: `odd/manga-chapter-memo-persistence/tasks`
- **Route declaration**: Inline fallback across tasks — subagent dispatch (`explore` / `general`) is unavailable in this runtime (`Model not found: opencode/kimi-k2.5`).
- **TDD mode**: `off` (source: default project configuration; runner: `./gradlew :domain:testDebugUnitTest`). Run applicable unit tests, Debug APK build, and live Android VM verification.
- **Delivery strategy**: `ask-on-risk` (user explicitly stated they will test and perform the commit/release on `main`; preserve existing uncommitted working tree changes and do not commit unless requested).

## Objective

Persist `SManga.memo` and `SChapter.memo` in SQLite (`tachiyomi.db`), domain models, mappers, chapter sync, reader chapter conversion, and backups — matching Mihon and Aniyomi's existing anime/episode `memo` persistence (`136.sqm`) — and refresh stale `NULL` covers for non-favorite browse entries in `NetworkToLocalManga`.

## Problem & Why

Extensions built against `tachiyomix 1.6+` (such as `Manhwa-Latino` / `Madara`) store short chapter slugs (`"capitulo-53-10"`) in `SChapter.url` and persist required routing metadata (`"mangaPath"`) inside `SChapter.memo`. While `animes` and `episodes` already persist `memo` via `MemoColumnAdapter` (`136.sqm`), `mangas` and `chapters` never received the column or mappers, causing `chapter.memo` to revert to `{}` when read back from SQLite and crashing chapter open with `IllegalStateException: Refresh the chapter list.`. Additionally, `NetworkToLocalManga` never updates `thumbnail_url` for existing non-favorite rows whose cover was previously `NULL`.

## Scope & Constraints

- Add SQLDelight migration `33.sqm` and `memo` columns/queries to `mangas.sq` and `chapters.sq` (with `DROP VIEW IF EXISTS libraryView` + `CREATE VIEW libraryView` in `33.sqm` so existing upgraded databases expose `M.memo` cleanly through `libraryView`).
- Wire `MemoColumnAdapter` in `AppModule`, `MangaMapper`, `MangaRepositoryImpl`, and `ChapterRepositoryImpl`.
- Propagate `memo` through `Manga`, `MangaUpdate`, `Chapter`, `ChapterUpdate`, `ShouldUpdateDbChapter`, `SyncChaptersWithSource`, `UpdateManga`, `Manga.kt` (`toSManga`/`copyFrom`/`toDomainManga`), `Chapter.kt` (`toSChapter`/`copyFromSChapter`/`toDbChapter`), `DbChapter.toDomainChapter`, `MangaScreenModel`, `MangaLibraryUpdateJob`, and backup/restore models (`BackupManga`, `BackupChapter`, `MangaBackupCreator`, `MangaRestorer`).
- Update `NetworkToLocalManga` so non-favorite local rows refresh `title` and `thumbnailUrl` in SQLite when the remote source provides updated non-blank values.
- Preserve all pre-existing uncommitted changes in the working tree; do not touch `LectorXD` HTML with site-specific hacks.

## Checklist

- [ ] **T1** — Add SQLDelight migration `33.sqm`, update `mangas.sq` and `chapters.sq`, and wire `MemoColumnAdapter` in `AppModule`, `MangaMapper`, `MangaRepositoryImpl`, and `ChapterRepositoryImpl`. *(Route: inline fallback)*
- [ ] **T2** — Add `memo` to domain models/updates (`Manga`, `MangaUpdate`, `Chapter`, `ChapterUpdate`, `ShouldUpdateDbChapter`) and refresh non-favorite `title`/`thumbnailUrl` in `NetworkToLocalManga`. *(Route: inline fallback)*
- [ ] **T3** — Propagate `memo` across app mappers, sync, reader, and backup/restore (`eu.kanade.domain...Manga`, `UpdateManga`, `eu.kanade.domain...Chapter`, `DbChapter`, `SyncChaptersWithSource`, `MangaScreenModel`, `MangaLibraryUpdateJob`, `BackupManga`, `BackupChapter`, `MangaBackupCreator`, `MangaRestorer`). *(Route: inline fallback)*
- [ ] **T4** — Add/run unit tests in `:domain:testDebugUnitTest` covering `ShouldUpdateDbChapter` (`memo` changes) and `NetworkToLocalManga` cover refresh. *(Route: inline fallback)*
- [ ] **T5** — Build and install `:app:assembleDebug` (`xyz.jmir.tachiyomi.mi.dev`) on the Android VM (`127.0.0.1:5565`), verify DB migration `32 -> 33`, refresh `Manhwa-Latino` chapters, and verify opening a chapter loads pages without `"Refresh the chapter list."`. *(Route: inline fallback)*

## Acceptance Criteria & Checks

1. `./gradlew :domain:testDebugUnitTest` passes.
2. `./gradlew :app:assembleDebug` compiles and packages cleanly.
3. Upgrading existing `tachiyomi.db` on `127.0.0.1:5565` preserves existing data, adds `memo` to `mangas` and `chapters`, and queries `libraryView` without column mismatch.
4. Refreshing a manga in `Manhwa-Latino` persists `chapters.memo` (`{"mangaPath":...}`) in SQLite, and opening a chapter in `ReaderActivity` loads pages without throwing `Refresh the chapter list.`.

## Progress & Evidence

- Pending implementation.
- **Next step**: Execute T1 (SQLDelight schema, migration `33.sqm`, repository & DI adapters).
