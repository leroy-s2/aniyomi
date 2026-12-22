@file:Suppress("PropertyName")

package eu.kanade.tachiyomi.source.model

import kotlinx.serialization.json.JsonObject
import java.io.Serializable

interface SManga : Serializable {

    var url: String

    var title: String

    /**
     * Alternative titles for the manga.
     *
     * @since tachiyomix 1.7
     */
    var altTitles: List<String>

    var thumbnail_url: String?

    /**
     * URL of the manga's banner image.
     *
     * @since tachiyomix 1.7
     */
    var banner: String?

    var artist: String?

    var author: String?

    var status: Int

    /**
     * Primary language of the manga.
     *
     * @since tachiyomix 1.7
     */
    var language: String?

    /**
     * Language the manga was originally published in.
     *
     * @since tachiyomix 1.7
     */
    var originalLanguage: String?

    /**
     * Age-based content rating of the manga.
     *
     * @since tachiyomix 1.7
     */
    var contentRating: ContentRating?

    /**
     * Source-provided rating of the manga.
     *
     * @since tachiyomix 1.7
     */
    var rating: Rating?

    var description: String?

    @Deprecated("Provide SManga.genres instead")
    var genre: String?

    var genres: List<String>

    /**
     * Links to other sites about the manga, such as its official site or where to buy it.
     *
     * @since tachiyomix 1.7
     */
    var externalLinks: List<ExternalLink>

    /**
     * Labelled information about the manga that has no property of its own.
     *
     * @since tachiyomix 1.7
     */
    var extraInfo: List<ExtraInfo>

    /**
     * Ids of the manga on trackers, keyed by tracker.
     *
     * @since tachiyomix 1.7
     */
    var trackers: Map<Tracker, String>

    /**
     * Counts for the whole manga.
     *
     * @since tachiyomix 1.7
     */
    var stats: Stats

    /**
     * Preferred reading mode provided by the source.
     *
     * @since tachiyomix 1.7
     */
    var readingMode: ReadingMode?

    var update_strategy: UpdateStrategy

    var initialized: Boolean

    /**
     * Extra metadata associated with the manga.
     *
     * The JSON object is not visible to users and intended for internal or source-specific
     * purposes.
     *
     * @since tachiyomix 1.6
     */
    var memo: JsonObject

    fun copy() = create().also {
        it.url = url
        it.title = title
        it.altTitles = altTitles
        it.artist = artist
        it.author = author
        it.description = description
        it.genres = genres
        it.status = status
        it.thumbnail_url = thumbnail_url
        it.banner = banner
        it.language = language
        it.originalLanguage = originalLanguage
        it.contentRating = contentRating
        it.rating = rating
        it.externalLinks = externalLinks
        it.extraInfo = extraInfo
        it.trackers = trackers
        it.stats = stats
        it.readingMode = readingMode
        it.update_strategy = update_strategy
        it.initialized = initialized
        it.memo = memo
    }

    /**
     * Rating of a manga on the source.
     *
     * @property score Percentile score, between 0 and 100.
     * @property votes Number of ratings behind [score], `null` if unknown.
     * @since tachiyomix 1.7
     */
    class Rating(
        val score: Int,
        val votes: Int? = null,
    )

    /**
     * Link to another site about a manga.
     *
     * @since tachiyomix 1.7
     */
    class ExternalLink(
        val label: String,
        val url: String,
        val language: String? = null,
    )

    /**
     * Entry of [SManga.extraInfo].
     *
     * @since tachiyomix 1.7
     */
    class ExtraInfo(
        val label: String,
        val value: String,
    )

    /**
     * Trackers a source can give the manga's id for in [SManga.trackers].
     *
     * @since tachiyomix 1.7
     */
    enum class Tracker {
        AniList,
        Bangumi,
        Comick,
        Hikka,
        Kitsu,
        MangaBaka,
        MangaUpdates,
        MyAnimeList,
        Shikimori,
        AnimePlanet,
        NovelUpdates,
    }

    /**
     * Counts for a manga on the source. A count is `null` if the source does not provide it.
     *
     * @since tachiyomix 1.7
     */
    data class Stats(
        val views: Long? = null,
        val likes: Long? = null,
        val followers: Long? = null,
    )

    enum class ContentRating {
        /** Suitable for all ages. */
        Everyone,

        /** Suitable for teens. */
        Teen,

        /** Suitable for mature readers. */
        Mature,

        /** Suitable for adults only. */
        Adults,
    }

    enum class ReadingMode {
        /** Pages read from right to left, as in most manga. */
        RightToLeft,

        /** Pages read from left to right, as in most comics. */
        LeftToRight,

        /** One continuous vertical strip, as in most webtoons. */
        LongStrip,
    }

    companion object {
        const val UNKNOWN = 0
        const val ONGOING = 1
        const val COMPLETED = 2
        const val LICENSED = 3
        const val PUBLISHING_FINISHED = 4

        /** The manga's publication stopped before its planned end. */
        const val CANCELLED = 5
        const val ON_HIATUS = 6

        /**
         * The source stopped releasing the manga, while its publication goes on.
         *
         * @since tachiyomix 1.7
         */
        const val DROPPED = 7

        /**
         * The manga is announced but hasn't started publishing.
         *
         * @since tachiyomix 1.7
         */
        const val UPCOMING = 8

        fun create(): SManga {
            return SMangaImpl()
        }
    }
}
