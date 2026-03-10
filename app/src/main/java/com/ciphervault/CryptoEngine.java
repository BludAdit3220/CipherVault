package com.ciphervault;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.nio.ByteBuffer;

/**
 * CryptoEngine - AES-256-GCM encryption with PBKDF2 key derivation
 *
 * File format (encrypted):
 * [4 bytes: magic "CVT\x01"] [16 bytes: salt] [12 bytes: IV] [N bytes: ciphertext+tag]
 */
public class CryptoEngine {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final String KEY_FACTORY = "PBKDF2WithHmacSHA256";
    private static final int KEY_SIZE = 256;
    private static final int GCM_TAG_LEN = 128; // bits
    private static final int GCM_IV_LEN = 12;   // bytes
    private static final int SALT_LEN = 16;      // bytes
    private static final int PBKDF2_ITERATIONS = 65536;

    // Magic header bytes: "CVT" + version 1
    private static final byte[] MAGIC = {0x43, 0x56, 0x54, 0x01};

    /**
     * Encrypt plaintext bytes with a password using AES-256-GCM.
     * @param plaintext  Raw file bytes
     * @param password   User password
     * @return Encrypted blob including salt and IV
     */
    public byte[] encrypt(byte[] plaintext, String password) throws Exception {
        // Generate random salt and IV
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[GCM_IV_LEN];
        random.nextBytes(salt);
        random.nextBytes(iv);

        // Derive AES key from password
        SecretKey key = deriveKey(password, salt);

        // Encrypt
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec paramSpec = new GCMParameterSpec(GCM_TAG_LEN, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, paramSpec);
        byte[] ciphertext = cipher.doFinal(plaintext);

        // Pack: MAGIC + SALT + IV + CIPHERTEXT
        ByteBuffer buffer = ByteBuffer.allocate(
                MAGIC.length + SALT_LEN + GCM_IV_LEN + ciphertext.length);
        buffer.put(MAGIC);
        buffer.put(salt);
        buffer.put(iv);
        buffer.put(ciphertext);
        return buffer.array();
    }

    /**
     * Decrypt an encrypted blob with a password.
     * @param encrypted  Encrypted blob (from encrypt())
     * @param password   User password
     * @return Decrypted plaintext bytes
     */
    public byte[] decrypt(byte[] encrypted, String password) throws Exception {
        if (encrypted.length < MAGIC.length + SALT_LEN + GCM_IV_LEN) {
            throw new IllegalArgumentException("Invalid or corrupted encrypted file.");
        }

        ByteBuffer buffer = ByteBuffer.wrap(encrypted);

        // Verify magic header
        byte[] magic = new byte[MAGIC.length];
        buffer.get(magic);
        for (int i = 0; i < MAGIC.length; i++) {
            if (magic[i] != MAGIC[i]) {
                throw new IllegalArgumentException(
                        "Not a CipherVault file or corrupted header.");
            }
        }

        // Extract salt and IV
        byte[] salt = new byte[SALT_LEN];
        byte[] iv = new byte[GCM_IV_LEN];
        buffer.get(salt);
        buffer.get(iv);

        // Remaining bytes = ciphertext + GCM tag
        byte[] ciphertext = new byte[buffer.remaining()];
        buffer.get(ciphertext);

        // Derive key and decrypt
        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        GCMParameterSpec paramSpec = new GCMParameterSpec(GCM_TAG_LEN, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, paramSpec);

        return cipher.doFinal(ciphertext); // throws AEADBadTagException on wrong password
    }

    /**
     * Derive a 256-bit AES key from password + salt using PBKDF2.
     */
    private SecretKey deriveKey(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_SIZE);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(KEY_FACTORY);
        byte[] keyBytes = factory.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return new SecretKeySpec(keyBytes, "AES");
    }
}
