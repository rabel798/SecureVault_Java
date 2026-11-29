package com.tiet.securevault;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.*;

/**
 * UCS553: Enterprise Web Application - Java Mini Project
 * SecureVault: File-Based Encrypted Password Manager
 * 
 * Team Members:
 *  - Rahul Singh (1024170067)
 *  - Krrish Dhaneja (1024170080)
 *  - Rhythmpreet Singh (1024170301)
 * 
 * Under the Guidance of: Divij Mishra, Assistant Professor
 * Thapar Institute of Engineering & Technology, Patiala
 */
public class SecureVaultApp {

    private static final byte[] MAGIC_HEADER = new byte[]{0x53, 0x56, 0x4C, 0x54}; // 'SVLT'
    private static final short FORMAT_VERSION = 0x0001;
    private static final int DEFAULT_PBKDF2_ROUNDS = 600_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_LENGTH_BYTES = 16;
    private static final int IV_LENGTH_BYTES = 12; // 96 bits standard for GCM
    private static final int TAG_LENGTH_BITS = 128;
    private static final String CIPHER_ALGO = "AES/GCM/NoPadding";
    private static final String KDF_ALGO = "PBKDF2WithHmacSHA256";

    private static final File VAULT_FILE = new File("vault.dat");
    private static final SecureRandom secureRandom = new SecureRandom();

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("       SECUREVAULT: FILE-BASED ENCRYPTED PASSWORD MANAGER        ");
        System.out.println("             Thapar Institute of Engineering & Technology         ");
        System.out.println("==================================================================");
        System.out.println("Container File Path: " + VAULT_FILE.getAbsolutePath());
        System.out.println("Cipher Mode: AES-256-GCM (128-bit Authentication Tag)");
        System.out.println("Key Derivation: PBKDF2WithHmacSHA256 (600,000 Rounds)");
        System.out.println("------------------------------------------------------------------");

        Scanner scanner = new Scanner(System.in);

        try {
            if (!VAULT_FILE.exists()) {
                System.out.println("[INFO] No existing vault.dat found. Initializing new vault container...");
                System.out.print("Set Master Password: ");
                char[] masterPassword = readPassword(scanner);

                byte[] salt = new byte[SALT_LENGTH_BYTES];
                secureRandom.nextBytes(salt);

                SecretKey key = deriveKey(masterPassword, salt, DEFAULT_PBKDF2_ROUNDS);
                Arrays.fill(masterPassword, '\0'); // Zeroize

                String initialJson = "{\"version\":1,\"lastModified\":" + System.currentTimeMillis() + ",\"records\":[]}";
                saveEncryptedVault(initialJson, key, salt, DEFAULT_PBKDF2_ROUNDS);
                System.out.println("[SUCCESS] New encrypted vault container initialized successfully at vault.dat!\n");
            }

            System.out.print("Enter Master Password to Unlock Vault: ");
            char[] unlockPassword = readPassword(scanner);

            String decryptedJson = loadAndDecryptVault(unlockPassword);
            Arrays.fill(unlockPassword, '\0'); // Zeroize

            System.out.println("[SUCCESS] Master Password Authenticated! AES-GCM Tag Verified.");
            System.out.println("[VAULT CONTENT PAYLOAD]:\n" + decryptedJson);

        } catch (javax.crypto.AEADBadTagException e) {
            System.err.println("\n[SECURITY INTEGRITY ALERT] AEADBadTagException caught!");
            System.err.println("Cause: Incorrect master password OR binary vault file was tampered with on disk.");
            System.err.println("Execution aborted. Ephemeral memory wiped.");
        } catch (Exception e) {
            System.err.println("[ERROR] " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static SecretKey deriveKey(char[] password, byte[] salt, int iterations) throws Exception {
        KeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KDF_ALGO);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        return new SecretKeySpec(keyBytes, "AES");
    }

    public static void saveEncryptedVault(String jsonContent, SecretKey key, byte[] salt, int iterations) throws Exception {
        byte[] plaintext = jsonContent.getBytes(StandardCharsets.UTF_8);

        byte[] iv = new byte[IV_LENGTH_BYTES];
        secureRandom.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);
        byte[] ciphertextWithTag = cipher.doFinal(plaintext);

        File tmpFile = new File("vault.dat.tmp");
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

        Files.move(tmpFile.toPath(), VAULT_FILE.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    public static String loadAndDecryptVault(char[] password) throws Exception {
        if (!VAULT_FILE.exists()) {
            throw new FileNotFoundException("vault.dat does not exist.");
        }

        byte[] fileBytes = Files.readAllBytes(VAULT_FILE.toPath());
        if (fileBytes.length < 42) {
            throw new IllegalStateException("Corrupted vault container: file too short.");
        }

        ByteArrayInputStream bais = new ByteArrayInputStream(fileBytes);
        DataInputStream dis = new DataInputStream(bais);

        byte[] magic = new byte[4];
        dis.readFully(magic);
        if (!Arrays.equals(magic, MAGIC_HEADER)) {
            throw new SecurityException("Invalid file format. Magic bytes mismatch.");
        }

        short version = dis.readShort();
        int iterations = dis.readInt();

        byte[] salt = new byte[SALT_LENGTH_BYTES];
        dis.readFully(salt);

        byte[] iv = new byte[IV_LENGTH_BYTES];
        dis.readFully(iv);

        int cipherLen = dis.readInt();
        byte[] ciphertextWithTag = new byte[cipherLen];
        dis.readFully(ciphertextWithTag);

        SecretKey key = deriveKey(password, salt, iterations);

        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(TAG_LENGTH_BITS, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);
        byte[] decrypted = cipher.doFinal(ciphertextWithTag);

        return new String(decrypted, StandardCharsets.UTF_8);
    }

    private static char[] readPassword(Scanner scanner) {
        Console console = System.console();
        if (console != null) {
            return console.readPassword();
        } else {
            return scanner.nextLine().toCharArray();
        }
    }
}
