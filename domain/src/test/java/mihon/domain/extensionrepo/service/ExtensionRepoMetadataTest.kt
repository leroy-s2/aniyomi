package mihon.domain.extensionrepo.service

import io.kotest.matchers.shouldBe
import kotlinx.serialization.json.Json
import kotlinx.serialization.protobuf.ProtoBuf
import mihon.domain.extensionrepo.model.ExtensionRepo
import org.junit.jupiter.api.Test

class ExtensionRepoMetadataTest {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }
    private val protoBuf = ProtoBuf { }
    private val baseUrl = "https://github.com/keiyoushi/extensions/raw/repo"

    @Test
    fun `decodes self-describing JSON index metadata`() {
        val payload = """
            {
              "name": "Keiyoushi",
              "badgeLabel": "KEI",
              "signingKey": "abc123",
              "contact": {
                "website": "https://keiyoushi.app",
                "discord": "https://discord.gg/keiyoushi"
              },
              "iconUrl": "https://example.com/icon.png",
              "extensionList": { "extensions": [] },
              "extensionListUrl": "https://example.com/index.pb"
            }
        """.trimIndent()

        val decoded = decodeSelfDescribingExtensionStore(payload.encodeToByteArray(), json, protoBuf)

        decoded?.toExtensionRepo(baseUrl) shouldBe ExtensionRepo(
            baseUrl = baseUrl,
            name = "Keiyoushi",
            shortName = "KEI",
            website = "https://keiyoushi.app",
            signingKeyFingerprint = "abc123",
        )
    }

    @Test
    fun `decodes protobuf index metadata and ignores unknown fields`() {
        val payload = pbString(1, "Keiyoushi") +
            pbString(2, "KEI") +
            pbString(3, "abc123") +
            pbMessage(4, pbString(1, "https://keiyoushi.app") + pbString(2, "https://discord.gg/keiyoushi")) +
            // Unknown varint field 100, simulating fields not modeled here (e.g. extensionList).
            byteArrayOf(0xA0.toByte(), 0x06, 0x01)

        val decoded = decodeSelfDescribingExtensionStore(payload, json, protoBuf)

        decoded?.toExtensionRepo(baseUrl) shouldBe ExtensionRepo(
            baseUrl = baseUrl,
            name = "Keiyoushi",
            shortName = "KEI",
            website = "https://keiyoushi.app",
            signingKeyFingerprint = "abc123",
        )
    }

    @Test
    fun `falls back to base URL when contact website is missing`() {
        val payload = """{"name":"Test","signingKey":"key"}"""

        val decoded = decodeSelfDescribingExtensionStore(payload.encodeToByteArray(), json, protoBuf)

        decoded?.toExtensionRepo(baseUrl) shouldBe ExtensionRepo(
            baseUrl = baseUrl,
            name = "Test",
            shortName = null,
            website = baseUrl,
            signingKeyFingerprint = "key",
        )
    }

    @Test
    fun `requires name and signing key`() {
        val missingName =
            decodeSelfDescribingExtensionStore("""{"signingKey":"key"}""".encodeToByteArray(), json, protoBuf)
        val missingKey = decodeSelfDescribingExtensionStore("""{"name":"Test"}""".encodeToByteArray(), json, protoBuf)
        val blankKey =
            decodeSelfDescribingExtensionStore(
                """{"name":"Test","signingKey":" "}""".encodeToByteArray(),
                json,
                protoBuf,
            )

        missingName?.toExtensionRepo(baseUrl) shouldBe null
        missingKey?.toExtensionRepo(baseUrl) shouldBe null
        blankKey?.toExtensionRepo(baseUrl) shouldBe null
    }

    @Test
    fun `returns null for empty or invalid payload`() {
        decodeSelfDescribingExtensionStore(ByteArray(0), json, protoBuf) shouldBe null
        decodeSelfDescribingExtensionStore("not-json".encodeToByteArray(), json, protoBuf) shouldBe null
        decodeSelfDescribingExtensionStore(byteArrayOf(0x00, 0x01), json, protoBuf) shouldBe null
    }

    private fun pbString(field: Int, value: String): ByteArray {
        val valueBytes = value.encodeToByteArray()
        return pbVarint((field shl 3) or 2) + pbVarint(valueBytes.size) + valueBytes
    }

    private fun pbMessage(field: Int, body: ByteArray): ByteArray {
        return pbVarint((field shl 3) or 2) + pbVarint(body.size) + body
    }

    private fun pbVarint(value: Int): ByteArray {
        val bytes = mutableListOf<Byte>()
        var remaining = value
        while (remaining >= 0x80) {
            bytes += ((remaining and 0x7F) or 0x80).toByte()
            remaining = remaining ushr 7
        }
        bytes += remaining.toByte()
        return bytes.toByteArray()
    }
}
