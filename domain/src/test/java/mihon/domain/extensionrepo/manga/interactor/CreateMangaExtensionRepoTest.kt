package mihon.domain.extensionrepo.manga.interactor

import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import mihon.domain.extensionrepo.manga.repository.MangaExtensionRepoRepository
import mihon.domain.extensionrepo.model.ExtensionRepo
import mihon.domain.extensionrepo.service.ExtensionRepoService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CreateMangaExtensionRepoTest {

    private lateinit var repository: MangaExtensionRepoRepository
    private lateinit var service: ExtensionRepoService
    private lateinit var createRepo: CreateMangaExtensionRepo

    private val baseUrl = "https://github.com/keiyoushi/extensions/raw/repo"
    private val repo = ExtensionRepo(
        baseUrl = baseUrl,
        name = "Keiyoushi",
        shortName = "KEI",
        website = "https://keiyoushi.app",
        signingKeyFingerprint = "abc123",
    )

    @BeforeEach
    fun beforeEach() {
        repository = mockk()
        service = mockk()
        createRepo = CreateMangaExtensionRepo(repository, service)
        coEvery { service.fetchRepoDetails(baseUrl) } returns repo
        coEvery { repository.insertRepo(any(), any(), any(), any(), any()) } just Runs
    }

    @Test
    fun `accepts index pb and json urls`() = runTest {
        createRepo.await("$baseUrl/index.pb") shouldBe CreateMangaExtensionRepo.Result.Success
        createRepo.await("$baseUrl/index.json") shouldBe CreateMangaExtensionRepo.Result.Success
        createRepo.await("$baseUrl/index.min.json") shouldBe CreateMangaExtensionRepo.Result.Success

        coVerify(exactly = 3) { service.fetchRepoDetails(baseUrl) }
    }

    @Test
    fun `rejects non index urls without fetching details`() = runTest {
        createRepo.await("$baseUrl/repo.json") shouldBe CreateMangaExtensionRepo.Result.InvalidUrl
        createRepo.await("http://example.com/index.pb") shouldBe CreateMangaExtensionRepo.Result.InvalidUrl

        coVerify(exactly = 0) { service.fetchRepoDetails(any()) }
    }

    @Test
    fun `returns invalid url when metadata cannot be fetched`() = runTest {
        coEvery { service.fetchRepoDetails(baseUrl) } returns null

        createRepo.await("$baseUrl/index.pb") shouldBe CreateMangaExtensionRepo.Result.InvalidUrl
    }
}
