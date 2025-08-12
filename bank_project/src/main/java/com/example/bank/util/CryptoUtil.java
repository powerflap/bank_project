package com.example.bank.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.*;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Component
public class CryptoUtil {

    private SecretKeySpec keySpec;

    public CryptoUtil(@Value("${crypto.secret:0123456789abcdef}") String secret){
        byte[] k = secret.getBytes();
        byte[] k2 = new byte[16];
        System.arraycopy(k,0,k2,0,Math.min(k.length,16));
        this.keySpec = new SecretKeySpec(k2,"AES");
    }

    public String encrypt(String plain){
        try {
            Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
            c.init(Cipher.ENCRYPT_MODE, keySpec);
            return Base64.getEncoder().encodeToString(c.doFinal(plain.getBytes()));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public String decrypt(String encrypted){
        try {
            Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
            c.init(Cipher.DECRYPT_MODE, keySpec);
            return new String(c.doFinal(Base64.getDecoder().decode(encrypted)));
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public String mask(String number){
        if(number==null || number.length()<4) return "****";
        String last4 = number.substring(number.length()-4);
        return "**** **** **** "+last4;
    }
}
