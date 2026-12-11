package service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Hash kata sandi PBKDF2WithHmacSHA256 beserta garam melalui javax.crypto. */
public final class HashSandi {
    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final int ITERASI = 120_000;
    private static final int PANJANG_BIT = 256;
    private static final SecureRandom ACAK = new SecureRandom();

    private HashSandi() {
    }

    public static String buat(String sandi) {
        byte[] garam = new byte[16];
        ACAK.nextBytes(garam);
        byte[] hash = turunkan(sandi, garam, ITERASI);
        return "pbkdf2_sha256$" + ITERASI + "$" + Base64.getEncoder().encodeToString(garam)
                + "$" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean cocok(String sandi, String tersimpan) {
        if (sandi == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !"pbkdf2_sha256".equals(bagian[0])) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] garam = Base64.getDecoder().decode(bagian[2]);
            byte[] diharapkan = Base64.getDecoder().decode(bagian[3]);
            return MessageDigest.isEqual(diharapkan, turunkan(sandi, garam, iterasi));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] turunkan(String sandi, byte[] garam, int iterasi) {
        PBEKeySpec spek = new PBEKeySpec(sandi.toCharArray(), garam, iterasi, PANJANG_BIT);
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(spek).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia.", e);
        } finally {
            spek.clearPassword();
        }
    }
}
