package com.chakray.api_users.security;

import com.chakray.api_users.exception.CryptoOperationException;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class CryptoService {

    private static final String KEY_32 = "0123456789abcdef0123456789abcdef";

    public String encrypt(String plainText) {
        try {
            SecretKeySpec key = new SecretKeySpec(KEY_32.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encrypted);
        } catch (Exception ex) {
            throw new CryptoOperationException("Password encryption failed", ex);
        }
    }

    public String decrypt(String cipherTextBase64) {
        try {
            SecretKeySpec key = new SecretKeySpec(KEY_32.getBytes(StandardCharsets.UTF_8), "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] decoded = Base64.getDecoder().decode(cipherTextBase64);
            byte[] decrypted = cipher.doFinal(decoded);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new CryptoOperationException("Password decryption failed", ex);
        }
    }
}