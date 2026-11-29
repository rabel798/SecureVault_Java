package com.tiet.securevault.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Arrays;

/**
 * Enterprise Cryptographic Engine implementing PBKDF2-HMAC-SHA256
 * and AES-256-GCM Authenticated Encryption with Associated Data (AEAD).
 * 
 * Complies with NIST SP 800-38D and RFC 2898.
 */
public class CryptoEngine {

    public static final String CIPHER_ALGO = "AES/GCM/NoPadding";
    public static final String KDF_ALGO = "PBKDF2WithHmacSHA256";

    public static final int DEFAULT_PBKDF2_ROUNDS = 600_000;
    public static final int KEY_LENGTH_BITS = 256;
    public static final int SALT_LENGTH_BYTES = 16;
    public static final int IV_LENGTH_BYTES = 12; // 96 bits standard for GCM
    public static final int TAG_LENGTH_BITS = 128;

    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * Derives a 256-bit AES secret key from a master password and salt using PBKDF2.
     */
    public static SecretKey deriveKey(char[] password, byte[] salt, int iterations) throws Exception {
        KeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGO);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    /**
     * Encrypts plaintext bytes using AES-256-GCM.
     * Appends the 16-byte (128-bit) authentication tag to the ciphertext.
     */
    public static byte[] encrypt(byte[] plaintext, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        return cipher.doFinal(plaintext);
    }

    /**
     * Decrypts ciphertext and verifies the GCM 128-bit authentication tag.
     * Throws javax.crypto.AEADBadTagException if the tag does not match or data is tampered.
     */
    public static byte[] decrypt(byte[] ciphertextWithTag, SecretKey key, byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        return cipher.doFinal(ciphertextWithTag);
    }

    /**
     * Generates cryptographically secure random bytes for salts and IVs.
     */
    public static byte[] generateRandomBytes(int length) {
        byte[] bytes = new byte[length];
        secureRandom.nextBytes(bytes);
        return bytes;
    }

    /**
     * Sanitizes sensitive memory by zeroizing mutable char arrays.
     */
    public static void wipeMemory(char[] sensitiveData) {
        if (sensitiveData != null) {
            Arrays.fill(sensitiveData, '\0');
        }
    }

    /**
     * Sanitizes sensitive byte arrays.
     */
    public static void wipeMemory(byte[] sensitiveData) {
        if (sensitiveData != null) {
            Arrays.fill(sensitiveData, (byte) 0);
        }
    }
}
