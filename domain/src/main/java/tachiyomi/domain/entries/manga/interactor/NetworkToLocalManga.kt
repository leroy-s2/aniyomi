package tachiyomi.domain.entries.manga.interactor

import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.entries.manga.model.MangaUpdate
import tachiyomi.domain.entries.manga.repository.MangaRepository

class NetworkToLocalManga(
    private val mangaRepository: MangaRepository,
) {

    suspend fun await(manga: Manga): Manga {
        val localManga = getManga(manga.url, manga.source)
        return when {
            localManga == null -> {
                val id = insertManga(manga)
                manga.copy(id = id!!)
            }
            !localManga.favorite -> {
                val newTitle = manga.title.takeIf { it.isNotBlank() && it != localManga.title }
                val newThumbnailUrl = manga.thumbnailUrl?.takeIf { it.isNotBlank() && it != localManga.thumbnailUrl }
                val newMemo = manga.memo.takeIf { it.isNotEmpty() && it != localManga.memo }
                if (newTitle != null || newThumbnailUrl != null || newMemo != null) {
                    mangaRepository.updateManga(
                        MangaUpdate(
                            id = localManga.id,
                            title = newTitle,
                            thumbnailUrl = newThumbnailUrl,
                            memo = newMemo,
                        ),
                    )
                }
                localManga.copy(
                    title = newTitle ?: localManga.title,
                    thumbnailUrl = newThumbnailUrl ?: localManga.thumbnailUrl,
                    memo = newMemo ?: localManga.memo,
                )
            }
            else -> {
                localManga
            }
        }
    }

    private suspend fun getManga(url: String, sourceId: Long): Manga? {
        return mangaRepository.getMangaByUrlAndSourceId(url, sourceId)
    }

    private suspend fun insertManga(manga: Manga): Long? {
        return mangaRepository.insertManga(manga)
    }
}
