package com.example.app.application.usecase;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.*;
import java.util.Base64;
public final class PasswordHasher {
    private static byte[] derive(String password,byte[] salt){
        PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,120000,256);
        try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
        catch(GeneralSecurityException ex){throw new IllegalStateException(ex);}finally{spec.clearPassword();}
    }
    public String hash(String password){byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);return Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt));}
    public boolean verify(String password,String stored){String[] p=stored.split(":");return MessageDigest.isEqual(derive(password,Base64.getDecoder().decode(p[0])),Base64.getDecoder().decode(p[1]));}
}
