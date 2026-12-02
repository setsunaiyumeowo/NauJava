package ru.KodinMD.NauJava.service;

public interface EncryptionService {
    String encrypt(String plainText);
    String decrypt(String cipherText);
}
