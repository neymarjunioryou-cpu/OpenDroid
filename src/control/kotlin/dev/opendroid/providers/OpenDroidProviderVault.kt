package dev.opendroid.providers

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * OpenDroid-owned provider record.
 *
 * API keys are never stored in plaintext preferences. The complete provider
 * document is encrypted with an Android Keystore AES-GCM key.
 */
data class OpenDroidProvider(
    val id: String,
    val name: String,
    val baseUrl: String,
    val model: String,
    val apiKey: String
)

object OpenDroidProviderVault {
    private const val PREFS = "opendroid.provider.vault"
    private const val DATA_KEY = "encrypted_provider_document"
    private const val KEY_ALIAS = "dev.opendroid.providers.aesgcm.v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    @Synchronized
    fun profiles(context: Context): List<OpenDroidProvider> {
        val document = readDocument(context)
        val array = document.optJSONArray("profiles") ?: JSONArray()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val id = item.optString("id")
                val name = item.optString("name")
                val baseUrl = item.optString("baseUrl")
                val model = item.optString("model")
                if (id.isNotBlank() && name.isNotBlank() && baseUrl.isNotBlank() && model.isNotBlank()) {
                    add(OpenDroidProvider(id, name, baseUrl, model, item.optString("apiKey")))
                }
            }
        }
    }

    @Synchronized
    fun activeId(context: Context): String? =
        readDocument(context).optString("activeId").takeIf { it.isNotBlank() }

    @Synchronized
    fun activeProfile(context: Context): OpenDroidProvider? {
        val selected = activeId(context) ?: return null
        return profiles(context).firstOrNull { it.id == selected }
    }

    @Synchronized
    fun save(context: Context, profile: OpenDroidProvider) {
        require(profile.id.isNotBlank())
        require(profile.name.isNotBlank())
        require(profile.baseUrl.isNotBlank())
        require(profile.model.isNotBlank())

        val document = readDocument(context)
        val old = document.optJSONArray("profiles") ?: JSONArray()
        val next = JSONArray()
        var replaced = false
        for (index in 0 until old.length()) {
            val item = old.optJSONObject(index) ?: continue
            if (item.optString("id") == profile.id) {
                next.put(profile.toJson())
                replaced = true
            } else {
                next.put(item)
            }
        }
        if (!replaced) next.put(profile.toJson())
        document.put("profiles", next)
        if (document.optString("activeId").isBlank()) document.put("activeId", profile.id)
        writeDocument(context, document)
    }

    @Synchronized
    fun activate(context: Context, id: String) {
        require(profiles(context).any { it.id == id }) { "Provider profile was not found." }
        val document = readDocument(context).put("activeId", id)
        writeDocument(context, document)
    }

    @Synchronized
    fun delete(context: Context, id: String) {
        val document = readDocument(context)
        val old = document.optJSONArray("profiles") ?: JSONArray()
        val next = JSONArray()
        for (index in 0 until old.length()) {
            val item = old.optJSONObject(index) ?: continue
            if (item.optString("id") != id) next.put(item)
        }
        document.put("profiles", next)
        if (document.optString("activeId") == id) {
            document.put("activeId", next.optJSONObject(0)?.optString("id") ?: "")
        }
        writeDocument(context, document)
    }

    private fun OpenDroidProvider.toJson() = JSONObject()
        .put("id", id)
        .put("name", name)
        .put("baseUrl", baseUrl)
        .put("model", model)
        .put("apiKey", apiKey)

    private fun readDocument(context: Context): JSONObject {
        val encoded = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(DATA_KEY, null) ?: return JSONObject()
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            require(payload.size > IV_BYTES) { "Stored provider data is incomplete." }
            val iv = payload.copyOfRange(0, IV_BYTES)
            val encrypted = payload.copyOfRange(IV_BYTES, payload.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_BITS, iv))
            JSONObject(String(cipher.doFinal(encrypted), StandardCharsets.UTF_8))
        } catch (error: Exception) {
            throw IllegalStateException(
                "OpenDroid could not decrypt saved provider data. The Android Keystore key may have been reset.",
                error
            )
        }
    }

    private fun writeDocument(context: Context, document: JSONObject) {
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val encrypted = cipher.doFinal(document.toString().toByteArray(StandardCharsets.UTF_8))
            val payload = cipher.iv + encrypted
            val encoded = Base64.encodeToString(payload, Base64.NO_WRAP)
            check(
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putString(DATA_KEY, encoded)
                    .commit()
            ) { "Could not persist the encrypted provider settings." }
        } catch (error: Exception) {
            throw IllegalStateException("OpenDroid could not encrypt provider settings.", error)
        }
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}
