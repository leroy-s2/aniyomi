# Support self-describing extension indexes for manga repos

## Objective

Allow adding and refreshing manga extension repositories whose index is
self-describing (`index.pb` / `index.json`) without a separate `repo.json`,
matching current Mihon behavior, so the official Keiyoushi URL
`https://github.com/keiyoushi/extensions/raw/repo/index.pb` can be added again.

## Problem

Current note: the user reported the add-repository dialog rejects the
Keiyoushi `index.pb` URL with "La dirección URL del repositorio no parece ser
correcta". Logcat shows the app fetches `.../repo/repo.json` and receives 404,
so `ExtensionRepoService.fetchRepoDetails` returns null and
`CreateMangaExtensionRepo` maps it to `InvalidUrl`.

Keiyoushi's `repo` branch now contains only `README.md`, `index.html`,
`index.json`, `index.pb`, and `release-assets.json`; there is no `repo.json`.
Its `index.pb` is gzipped protobuf with metadata fields matching Mihon's
`NetworkExtensionStore` (1 name, 2 badgeLabel, 3 signingKey, 4 contact,
5 iconUrl, 101 extensionList, 102 extensionListUrl). `index.json` carries the
same metadata as a JSON object. Mihon's `ExtensionStoreService.fetch` loads the
index directly and derives repository metadata from it.

Aniyomi's manga side still requires `repo.json` in
`domain/.../ExtensionRepoService.kt`. Separately, the manga protobuf model in
`MangaExtensionApi.kt` declares `sources` at `@ProtoNumber(9)` while
Keiyoushi manga extensions use field 8, so extension sources/language are
dropped when parsing `index.pb`.

## Scope

- `domain/src/main/java/mihon/domain/extensionrepo/service/ExtensionRepoService.kt`
- `domain/src/main/java/mihon/domain/extensionrepo/service/ExtensionRepoDto.kt`
- `domain/src/main/java/mihon/domain/extensionrepo/manga/interactor/CreateMangaExtensionRepo.kt`
- `app/src/main/java/eu/kanade/tachiyomi/extension/manga/api/MangaExtensionApi.kt`
- `app/src/main/java/eu/kanade/domain/DomainModule.kt` (only if injecting ProtoBuf)
- New unit test under `domain/src/test/.../extensionrepo/`

## Constraints

- Keep legacy repos working: `repo.json` remains the first choice, and
  `index.min.json` list parsing must not regress.
- Preserve existing manga repo database schema and backup/restore behavior.
- Do not change anime extension handling.
- Technical artifacts in English.

## Tasks

- [x] T1 Extend `ExtensionRepoService` to fall back to a self-describing index
      (`index.pb`, then `index.json`) when `repo.json` is unavailable: handle
      gzip, decode protobuf or JSON metadata, map to `ExtensionRepo`
      (`name`, `shortName = badgeLabel`, `website = contact.website`,
      `signingKeyFingerprint = signingKey`).
- [x] T2 Accept `/index.json` in `CreateMangaExtensionRepo` URL regex and strip
      the suffix when deriving `baseUrl`.
- [x] T3 Fix manga protobuf `sources` field number from 9 to 8 in
      `MangaExtensionApi`.
- [x] T4 Add unit tests covering metadata decode from JSON and protobuf (and
      gzip if extracted) plus URL/baseUrl handling as applicable.
- [x] T5 Build x86_64 debug APK, install over existing debug app on the VM,
      verify adding the Keiyoushi `index.pb` URL succeeds and extensions list.

## Verification

- `ANDROID_HOME=/home/leroy/Android/Sdk ./gradlew :domain:testDebugUnitTest --tests 'mihon.domain.extensionrepo.*' --console=plain`: 8/8 tests passed (ExtensionRepoMetadataTest, CreateMangaExtensionRepoTest).
- `ANDROID_HOME=/home/leroy/Android/Sdk ./gradlew :app:assembleDebug --console=plain`: BUILD SUCCESSFUL (D8 Kotlin metadata warnings are pre-existing).
- On VM (`adb -s 127.0.0.1:5565`): installed `app-x86_64-debug.apk` with `-r`; added `https://github.com/keiyoushi/extensions/raw/repo/index.pb` via `tachiyomi://add-repo` deep link; logcat shows repo.json 404 fallback to `GET .../index.pb` (302 to raw, 304 cached) and the "Keiyoushi" repo appeared in the list.
- Extension list loaded from Keiyoushi; all four target extensions are present with parsed language:
  - Olympus Scanlation 1.6.6 (Español)
  - Webtoon Hentai (unoriginal) 1.6.1 (English)
  - Manhwa-Latino 1.6.76 (Español)
  - DragonTranslation.org 1.6.73 (Español)

## TDD / checks

- No session TDD configuration was found in the repository or agent
  instructions; use functional checks: targeted unit tests (`:domain:testDebugUnitTest`),
  `:app:compileDebugKotlin` through `assembleDebug`, and on-device verification
  on the VM (`127.0.0.1:5565`).

## Delivery

- Local fix only; no commit or push requested. Delivery strategy default
  `ask-on-risk`; change is well under 400 authored lines.

## Progress

- Root cause confirmed via logcat (`GET .../repo.json` -> 404) and inspection
  of Keiyoushi `repo` branch contents.
- T1-T5 complete; metadata fallback, `/index.json` URL handling, manga
  `sources` field fix, unit tests, build, install and on-VM repo/extension
  list verification all done.

## Next step

- Wait for the user to install the four target extensions from the Keiyoushi
  list, then reproduce their failures from logcat and compare with Mihon.
