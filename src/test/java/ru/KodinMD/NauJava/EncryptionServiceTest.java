package ru.KodinMD.NauJava;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import ru.KodinMD.NauJava.service.EncryptionService;
import ru.KodinMD.NauJava.service.EncryptionServiceImpl;

class EncryptionServiceTest {
    private static final String KEY = "test-key";
    private static final String SECRET = "abcDEF123!@#";
    private final EncryptionService encryptionService = new EncryptionServiceImpl(KEY);
    @Test
    void testEncryptAndDecrypt(){
        String encrypted = encryptionService.encrypt(SECRET);
        Assertions.assertNotEquals(SECRET, encrypted);
        Assertions.assertFalse(encrypted.contains(SECRET));
        Assertions.assertEquals(SECRET, encryptionService.decrypt(encrypted));
    }
    @Test
    void testEncryptTwice(){
        String first = encryptionService.encrypt(SECRET);
        String second = encryptionService.encrypt(SECRET);
        Assertions.assertNotEquals(first, second);
        Assertions.assertEquals(SECRET, encryptionService.decrypt(first));
        Assertions.assertEquals(SECRET, encryptionService.decrypt(second));
    }
    @Test
    void testEncryptMaxLength(){
        String secret = "x".repeat(256);
        String encrypted = encryptionService.encrypt(secret);
        Assertions.assertTrue(encrypted.length() <= 512);
        Assertions.assertEquals(secret, encryptionService.decrypt(encrypted));
    }
    @Test
    void testDecryptWithOtherKey(){
        String encrypted = encryptionService.encrypt(SECRET);
        EncryptionService other = new EncryptionServiceImpl("other-key");
        Assertions.assertThrows(IllegalStateException.class, () -> other.decrypt(encrypted));
    }
    @Test
    void testDecryptWrongValue(){
        Assertions.assertThrows(IllegalStateException.class, () -> encryptionService.decrypt("not encrypted value"));
        Assertions.assertThrows(IllegalStateException.class, () -> encryptionService.decrypt(""));
    }
    @Test
    void testEmptyKey(){
        Assertions.assertThrows(IllegalStateException.class, () -> new EncryptionServiceImpl(""));
        Assertions.assertThrows(IllegalStateException.class, () -> new EncryptionServiceImpl(null));
    }
}
