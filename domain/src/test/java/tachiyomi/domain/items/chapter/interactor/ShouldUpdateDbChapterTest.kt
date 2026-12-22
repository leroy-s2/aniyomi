package tachiyomi.domain.items.chapter.interactor

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import tachiyomi.domain.items.chapter.model.Chapter

@Execution(ExecutionMode.CONCURRENT)
class ShouldUpdateDbChapterTest {

    private val interactor = ShouldUpdateDbChapter()

    @Test
    fun `returns false when chapter fields and memo are unchanged`() {
        val memo = buildJsonObject {
            put("mangaPath", JsonPrimitive("/comic/44669"))
        }
        val dbChapter = Chapter.create().copy(
            url = "capitulo-53-10",
            name = "Capitulo 53.10",
            memo = memo,
        )
        val sourceChapter = dbChapter.copy()

        interactor.await(dbChapter, sourceChapter) shouldBe false
    }

    @Test
    fun `returns true when chapter memo changes`() {
        val dbChapter = Chapter.create().copy(
            url = "capitulo-53-10",
            name = "Capitulo 53.10",
        )
        val sourceChapter = dbChapter.copy(
            memo = buildJsonObject {
                put("mangaPath", JsonPrimitive("/comic/44669"))
            },
        )

        interactor.await(dbChapter, sourceChapter) shouldBe true
    }
}
