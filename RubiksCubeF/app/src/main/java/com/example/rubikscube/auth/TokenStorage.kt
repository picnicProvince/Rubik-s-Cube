package com.example.rubikscube.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class TokenStorage(context: Context) {

    private val preferences = context.getSharedPreferences(
        "auth_tokens",
        Context.MODE_PRIVATE
    )

    private val keyAlias = "rubiks_cube_auth_key"
    private val keyStoreName = "AndroidKeyStore"

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(keyStoreName)
        keyStore.load(null)

        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            keyStoreName
        )

        val specification = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(specification)
        return keyGenerator.generateKey()
    }

    private fun encrypt(value: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())

        val encrypted = cipher.doFinal(value.toByteArray(Charsets.UTF_8))

        // Store IV followed by encrypted data.
        val combined = cipher.iv + encrypted

        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String? {
        val combined = Base64.decode(value, Base64.NO_WRAP)

        // AES-GCM normally uses a 12-byte IV.
        require(combined.size > 12) { "Invalid encrypted token data" }

        val iv = combined.copyOfRange(0, 12)
        val encrypted = combined.copyOfRange(12, combined.size)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            getOrCreateKey(),
            GCMParameterSpec(128, iv)
        )

        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }

    fun saveTokens(accessToken: String, refreshToken: String) {
        val encryptedAccess = encrypt(accessToken)
        val encryptedRefresh = encrypt(refreshToken)

        preferences.edit()
            .putString("access_token", encryptedAccess)
            .putString("refresh_token", encryptedRefresh)
            .apply()
    }

    fun getAccessToken(): String? {
        val stored = preferences.getString("access_token", null)
            ?: return null
        return decrypt(stored)
    }

    fun getRefreshToken(): String? {
        val stored = preferences.getString("refresh_token", null)
            ?: return null
        return decrypt(stored)
    }

    fun clearTokens() {
        preferences.edit().clear().apply()
    }
}
