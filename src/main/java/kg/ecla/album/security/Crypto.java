package kg.ecla.album.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/**
 * Encrypts and decrypts text with AES-GCM.
 * The key is made from the user's password and key_salt at login and lives
 * ONLY in this object in memory; it is never written to disk. On logout the
 * object is thrown away, so the key is gone.
 */
public class Crypto {

    private static final int IV_BYTES = 12;     // GCM standard: 12-byte random IV
    private static final int TAG_BITS = 128;    // authentication tag: detects changed data

    private final SecretKey key;

    public Crypto(char[] password, byte[] keySalt) throws GeneralSecurityException {
        key = new SecretKeySpec(PasswordUtil.pbkdf2(password, keySalt), "AES");
    }

    /** Plain text -> Base64 of (IV + encrypted bytes). Every call uses a new random IV. */
    public String encrypt(String plain) throws GeneralSecurityException {
        byte[] iv = PasswordUtil.randomBytes(IV_BYTES);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
        byte[] encrypted = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
        byte[] out = ByteBuffer.allocate(IV_BYTES + encrypted.length).put(iv).put(encrypted).array();
        return Base64.getEncoder().encodeToString(out);
    }

    /** Base64 of (IV + encrypted bytes) -> plain text. Fails if the key is wrong or the data was changed. */
    public String decrypt(String stored) throws GeneralSecurityException {
        byte[] all = Base64.getDecoder().decode(stored);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, IV_BYTES));
        byte[] plain = cipher.doFinal(all, IV_BYTES, all.length - IV_BYTES);
        return new String(plain, StandardCharsets.UTF_8);
    }
}
