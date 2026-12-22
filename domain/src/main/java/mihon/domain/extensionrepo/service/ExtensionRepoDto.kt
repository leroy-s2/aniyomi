package mihon.domain.extensionrepo.service

import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.json.Json
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.protobuf.ProtoNumber
import mihon.domain.extensionrepo.model.ExtensionRepo

@Serializable
data class ExtensionRepoMetaDto(
    val meta: ExtensionRepoDto,
)

@Serializable
data class ExtensionRepoDto(
    val name: String,
    val shortName: String?,
    val website: String,
    val signingKeyFingerprint: String,
)

fun ExtensionRepoMetaDto.toExtensionRepo(baseUrl: String): ExtensionRepo {
    return ExtensionRepo(
        baseUrl = baseUrl,
        name = meta.name,
        shortName = meta.shortName,
        website = meta.website,
        signingKeyFingerprint = meta.signingKeyFingerprint,
    )
}

@Serializable
internal data class ExtensionStoreMetaDto(
    @ProtoNumber(1) val name: String? = null,
    @ProtoNumber(2) val badgeLabel: String? = null,
    @ProtoNumber(3) val signingKey: String? = null,
    @ProtoNumber(4) val contact: Contact? = null,
    @ProtoNumber(5) val iconUrl: String? = null,
) {
    @Serializable
    data class Contact(
        @ProtoNumber(1) val website: String? = null,
        @ProtoNumber(2) val discord: String? = null,
    )

    fun toExtensionRepo(baseUrl: String): ExtensionRepo? {
        val repoName = name?.takeIf { it.isNotBlank() } ?: return null
        val repoSigningKey = signingKey?.takeIf { it.isNotBlank() } ?: return null
        return ExtensionRepo(
            baseUrl = baseUrl,
            name = repoName,
            shortName = badgeLabel,
            website = contact?.website?.takeIf { it.isNotBlank() } ?: baseUrl,
            signingKeyFingerprint = repoSigningKey,
        )
    }
}

internal fun decodeSelfDescribingExtensionStore(
    bytes: ByteArray,
    json: Json,
    protoBuf: ProtoBuf,
): ExtensionStoreMetaDto? {
    if (bytes.isEmpty()) return null
    return try {
        if (bytes.first() == '{'.code.toByte()) {
            json.decodeFromString(ExtensionStoreMetaDto.serializer(), bytes.decodeToString())
        } else {
            protoBuf.decodeFromByteArray(ExtensionStoreMetaDto.serializer(), bytes)
        }
    } catch (_: Exception) {
        null
    }
}
