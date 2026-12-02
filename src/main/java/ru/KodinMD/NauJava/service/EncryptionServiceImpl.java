package ru.KodinMD.NauJava.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionServiceImpl implements EncryptionService{
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String KEY_HASH = "SHA-256";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 128;
    private final SecretKey secretKey;
    private final SecureRandom random = new SecureRandom();
    @Autowired
    public EncryptionServiceImpl(@Value("${app.encryption.key:}") String key){
        if (key == null || key.isBlank()){
            throw new IllegalStateException("Encryption key is not set, define PASSGEN_KEY");
        }
        this.secretKey = buildKey(key);
    }
    @Override
    public String encrypt(String plainText){
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, iv));
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            byte[] result = new byte[IV_LENGTH + encrypted.length];
            System.arraycopy(iv, 0, result, 0, IV_LENGTH);
            System.arraycopy(encrypted, 0, result, IV_LENGTH, encrypted.length);
            return Base64.getEncoder().encodeToString(result);
        } catch (GeneralSecurityException e){
            throw new IllegalStateException("Encryption failed", e);
        }
    }
    @Override
    public String decrypt(String cipherText){
        try {
            byte[] data = Base64.getDecoder().decode(cipherText);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH, data, 0, IV_LENGTH));
            byte[] decrypted = cipher.doFinal(data, IV_LENGTH, data.length - IV_LENGTH);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e){
            throw new IllegalStateException("Decryption failed", e);
        }
    }
    private SecretKey buildKey(String key){
        try {
            byte[] hash = MessageDigest.getInstance(KEY_HASH).digest(key.getBytes(StandardCharsets.UTF_8));
            return new SecretKeySpec(hash, ALGORITHM);
        } catch (GeneralSecurityException e){
            throw new IllegalStateException("Encryption key cannot be created", e);
        }
    }
}
