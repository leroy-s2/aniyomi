@file:Suppress("PropertyName")

package eu.kanade.tachiyomi.data.database.models.manga

import eu.kanade.tachiyomi.source.model.SChapter
import kotlinx.serialization.json.JsonObject

class ChapterImpl : Chapter {

    override var id: Long? = null

    override var manga_id: Long? = null

    override lateinit var url: String

    override lateinit var name: String

    override var scanlator: String? = null

    override var scanlators: List<String> = emptyList()

    override var read: Boolean = false

    override var bookmark: Boolean = false

    override var last_page_read: Int = 0

    override var date_fetch: Long = 0

    override var date_upload: Long = 0

    override var chapter_number: Float = 0f

    override var number: String? = null

    override var volume: String? = null

    override var thumbnail: SChapter.Thumbnail? = null

    override var language: String? = null

    override var contentAccess: SChapter.ContentAccess = SChapter.ContentAccess.Open

    override var note: String? = null

    override var stats: SChapter.Stats = SChapter.Stats()

    override var hasMusic: Boolean = false

    override var memo: JsonObject = JsonObject(emptyMap())

    override var source_order: Int = 0

    override var last_modified: Long = 0

    override var version: Long = 0

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false

        val chapter = other as Chapter
        if (url != chapter.url) return false
        return id == chapter.id
    }

    override fun hashCode(): Int {
        return url.hashCode() + id.hashCode()
    }
}
