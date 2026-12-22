package tachiyomi.domain.entries.manga.interactor

import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.junit.jupiter.api.Test
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.entries.manga.model.MangaUpdate
import tachiyomi.domain.entries.manga.repository.MangaRepository

class NetworkToLocalMangaTest {

    @Test
    fun `updates non-favorite local manga cover title and memo when remote provides new values`() = runTest {
        val repository = mockk<MangaRepository>()
        val existing = Manga.create().copy(
            id = 42L,
            source = 10L,
            url = "/manhwa/example",
            title = "Old Title",
            thumbnailUrl = null,
            favorite = false,
        )
        val remoteMemo = buildJsonObject {
            put("slug", JsonPrimitive("example"))
        }
        val incoming = existing.copy(
            id = -1L,
            title = "New Title",
            thumbnailUrl = "https://cdn.example.com/cover.webp",
            memo = remoteMemo,
        )

        coEvery { repository.getMangaByUrlAndSourceId("/manhwa/example", 10L) } returns existing
        coEvery { repository.updateManga(any()) } returns true

        val result = NetworkToLocalManga(repository).await(incoming)

        result.title shouldBe "New Title"
        result.thumbnailUrl shouldBe "https://cdn.example.com/cover.webp"
        result.memo shouldBe remoteMemo
        coVerify(exactly = 1) {
            repository.updateManga(
                MangaUpdate(
                    id = 42L,
                    title = "New Title",
                    thumbnailUrl = "https://cdn.example.com/cover.webp",
                    memo = remoteMemo,
                ),
            )
        }
    }

    @Test
    fun `does not overwrite favorite local manga from browse`() = runTest {
        val repository = mockk<MangaRepository>()
        val existing = Manga.create().copy(
            id = 7L,
            source = 10L,
            url = "/manhwa/fav",
            title = "Custom Title",
            thumbnailUrl = "https://cdn.example.com/custom.webp",
            favorite = true,
        )
        val incoming = existing.copy(
            id = -1L,
            title = "Remote Title",
            thumbnailUrl = "https://cdn.example.com/remote.webp",
        )

        coEvery { repository.getMangaByUrlAndSourceId("/manhwa/fav", 10L) } returns existing

        val result = NetworkToLocalManga(repository).await(incoming)

        result shouldBe existing
        coVerify(exactly = 0) { repository.updateManga(any()) }
    }
}
