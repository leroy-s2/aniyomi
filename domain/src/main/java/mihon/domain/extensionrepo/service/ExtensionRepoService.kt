package mihon.domain.extensionrepo.service

import eu.kanade.tachiyomi.network.GET
import eu.kanade.tachiyomi.network.NetworkHelper
import eu.kanade.tachiyomi.network.awaitSuccess
import eu.kanade.tachiyomi.network.parseAs
import kotlinx.serialization.json.Json
import kotlinx.serialization.protobuf.ProtoBuf
import logcat.LogPriority
import mihon.domain.extensionrepo.model.ExtensionRepo
import okio.BufferedSource
import okio.buffer
import okio.gzip
import tachiyomi.core.common.util.lang.withIOContext
import tachiyomi.core.common.util.system.logcat
import kotlin.coroutines.cancellation.CancellationException

class ExtensionRepoService(
    networkHelper: NetworkHelper,
    private val json: Json,
    private val protoBuf: ProtoBuf,
) {
    val client = networkHelper.client

    suspend fun fetchRepoDetails(
        repo: String,
    ): ExtensionRepo? {
        return withIOContext {
            fetchLegacyRepoDetails(repo) ?: fetchSelfDescribingRepoDetails(repo)
        }.also {
            if (it == null) {
                logcat(LogPriority.ERROR) { "Failed to fetch repo details for $repo" }
            }
        }
    }

    private suspend fun fetchLegacyRepoDetails(repo: String): ExtensionRepo? {
        return try {
            with(json) {
                client.newCall(GET("$repo/repo.json"))
                    .awaitSuccess()
                    .parseAs<ExtensionRepoMetaDto>()
                    .toExtensionRepo(baseUrl = repo)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logcat(LogPriority.DEBUG, e) { "Failed to fetch legacy repo details for $repo" }
            null
        }
    }

    private suspend fun fetchSelfDescribingRepoDetails(repo: String): ExtensionRepo? {
        for (indexName in listOf("index.pb", "index.json")) {
            try {
                val response = client.newCall(GET("$repo/$indexName")).awaitSuccess()
                val metadata = response.body.source().decompressIfGzipped().use { source ->
                    decodeSelfDescribingExtensionStore(source.readByteArray(), json, protoBuf)
                }
                metadata?.toExtensionRepo(baseUrl = repo)?.let { return it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logcat(LogPriority.DEBUG, e) { "Failed to fetch self-describing index $repo/$indexName" }
            }
        }
        return null
    }

    private fun BufferedSource.decompressIfGzipped(): BufferedSource {
        val isGzip = peek().use { peeked ->
            try {
                peeked.readShort().toInt() == 0x1f8b
            } catch (_: Exception) {
                false
            }
        }
        return if (isGzip) gzip().buffer() else this
    }
}
