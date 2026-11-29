package com.tiet.securevault.storage;

import com.tiet.securevault.crypto.CryptoEngine;
import com.tiet.securevault.model.VaultData;

import javax.crypto.AEADBadTagException;
import javax.crypto.SecretKey;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * Binary storage engine for the encrypted vault container file (vault.dat).
 * Enforces two-phase atomic file commit and reads/writes the 42-byte SVLT binary header.
 */
public class FileStorageHandler {

    public static final byte[] MAGIC_HEADER = new byte[]{0x53, 0x56, 0x4C, 0x54}; // 'SVLT'
    public static final short FORMAT_VERSION = 0x0001;

    public static class VaultSession {
        public final VaultData vaultData;
        public final SecretKey sessionKey;
        public final byte[] salt;
        public final int iterations;

        public VaultSession(VaultData vaultData, SecretKey sessionKey, byte[] salt, int iterations) {
            this.vaultData = vaultData;
            this.sessionKey = sessionKey;
            this.salt = salt;
            this.iterations = iterations;
        }
    }

    /**
     * Unlocks and decrypts an existing vault container.
     */
    public static VaultSession unlockVault(File file, char[] masterPassword) throws Exception {
        if (!file.exists()) {
            throw new FileNotFoundException("Container file does not exist: " + file.getAbsolutePath());
        }

        byte[] fileBytes = Files.readAllBytes(file.toPath());
        if (fileBytes.length < 42) {
            throw new IllegalStateException("Corrupted vault container: file size is less than 42 bytes.");
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(fileBytes);
        DataInputStream dis = new DataInputStream(bais);

        byte[] magic = new byte[4];
        dis.readFully(magic);
        if (!Arrays.equals(magic, MAGIC_HEADER)) {
            throw new SecurityException("Invalid file format. Magic bytes mismatch (expected SVLT).");
        }

        short version = dis.readShort();
        int iterations = dis.readInt();

        byte[] salt = new byte[CryptoEngine.SALT_LENGTH_BYTES];
        dis.readFully(salt);

        byte[] iv = new byte[CryptoEngine.IV_LENGTH_BYTES];
        dis.readFully(iv);

        int cipherLen = dis.readInt();
        if (cipherLen <= 0 || cipherLen > fileBytes.length - 42) {
            throw new IllegalStateException("Invalid ciphertext length declared in binary header.");
        }

        byte[] ciphertextWithTag = new byte[cipherLen];
        dis.readFully(ciphertextWithTag);

        // Derive 256-bit AES key via PBKDF2
        SecretKey key = CryptoEngine.deriveKey(masterPassword, salt, iterations);

        // Decrypt with AES-256-GCM. If password is wrong or bit tampered, throws AEADBadTagException
        byte[] plaintextBytes = CryptoEngine.decrypt(ciphertextWithTag, key, iv);

        String json = new String(plaintextBytes, StandardCharsets.UTF_8);
        VaultData vaultData = VaultData.fromJson(json);

        return new VaultSession(vaultData, key, salt, iterations);
    }

    /**
     * Saves vault state to disk using two-phase atomic commit (.tmp + atomic move).
     */
    public static void saveVault(File file, VaultData vaultData, SecretKey sessionKey, byte[] salt, int iterations) throws Exception {
        byte[] plaintext = vaultData.toJson().getBytes(StandardCharsets.UTF_8);

        // Always generate a fresh 96-bit random IV for every save operation
        byte[] iv = CryptoEngine.generateRandomBytes(CryptoEngine.IV_LENGTH_BYTES);

        // Encrypt with AES-256-GCM
        byte[] ciphertextWithTag = CryptoEngine.encrypt(plaintext, sessionKey, iv);

        File tmpFile = new File(file.getParentFile(), file.getName() + ".tmp");
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(tmpFile))) {
            dos.write(MAGIC_HEADER);
            dos.writeShort(FORMAT_VERSION);
            dos.writeInt(iterations);
            dos.write(salt);
            dos.write(iv);
            dos.writeInt(ciphertextWithTag.length);
            dos.write(ciphertextWithTag);
            dos.flush();
        }

        // Two-Phase Atomic Move
        Files.move(tmpFile.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Initializes a new encrypted vault container file with an empty records list.
     */
    public static VaultSession createNewVault(File file, char[] masterPassword) throws Exception {
        byte[] salt = CryptoEngine.generateRandomBytes(CryptoEngine.SALT_LENGTH_BYTES);
        int iterations = CryptoEngine.DEFAULT_PBKDF2_ROUNDS;

        SecretKey key = CryptoEngine.deriveKey(masterPassword, salt, iterations);
        VaultData vaultData = new VaultData();

        saveVault(file, vaultData, key, salt, iterations);
        return new VaultSession(vaultData, key, salt, iterations);
    }

    /**
     * Deliberately flips one bit in the ciphertext of the vault file.
     * Used for live university viva demonstration of AEAD integrity checking.
     */
    public static void tamperBitInFile(File file) throws Exception {
        if (!file.exists()) throw new FileNotFoundException("Cannot tamper non-existent file.");

        byte[] bytes = Files.readAllBytes(file.toPath());
        if (bytes.length > 50) {
            // Flip the last bit of offset 45 (inside ciphertext)
            bytes[45] ^= 0x01;
            Files.write(file.toPath(), bytes);
        }
    }
}
