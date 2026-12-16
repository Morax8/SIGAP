package com.example.siaga.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Enkripsi teks kecil (data diri, profil medis, kontak darurat, token) dengan
 * kunci AES-256-GCM di Android Keystore.
 *
 * Kuncinya dibuat di dalam Keystore dan tidak pernah bisa dibaca aplikasi,
 * jadi isi DataStore yang tersalin keluar HP (root, backup) tidak bisa dibuka.
 * Konsekuensinya: kalau kunci hilang (mis. data aplikasi dihapus), data lama
 * dianggap kosong, bukan bikin crash.
 *
 * Format hasil: "enc1:" + Base64(IV 12 byte + ciphertext + tag).
 */
object SecureBox {

    private const val KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "siaga_data_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val PREFIX = "enc1:"
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val out = cipher.iv + encrypted
        return PREFIX + Base64.encodeToString(out, Base64.NO_WRAP)
    }

    /**
     * Buka teks hasil [encrypt]. Teks tanpa awalan "enc1:" dianggap data lama
     * yang belum terenkripsi dan dikembalikan apa adanya (dienkripsi ulang
     * saat disimpan berikutnya). null kalau gagal dibuka.
     */
    fun decrypt(stored: String?): String? {
        if (stored == null) return null
        if (!stored.startsWith(PREFIX)) return stored
        return try {
            val bytes = Base64.decode(stored.removePrefix(PREFIX), Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                key(),
                GCMParameterSpec(TAG_BITS, bytes, 0, IV_SIZE),
            )
            String(cipher.doFinal(bytes, IV_SIZE, bytes.size - IV_SIZE), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    /** Hapus kunci: semua data terenkripsi lama otomatis tidak terbaca lagi. */
    fun destroyKey() {
        runCatching {
            KeyStore.getInstance(KEYSTORE).apply { load(null) }.deleteEntry(KEY_ALIAS)
        }
    }

    @Synchronized
    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }
}
