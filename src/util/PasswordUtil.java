package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class PasswordUtil {

    private static final SecureRandom RANDOM =
            new SecureRandom();

    private static final int MIN_PASSWORD_LENGTH = 6;

    private PasswordUtil() {
    }

    public static String buatSalt() {
        byte[] bytes = new byte[8];
        RANDOM.nextBytes(bytes);

        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }

        return sb.toString();
    }

    public static String hash(
            String salt,
            String password) {

        try {
            MessageDigest md =
                    MessageDigest.getInstance("SHA-256");

            byte[] hasil = md.digest(
                    (salt + password)
                            .getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder sb = new StringBuilder();

            for (byte b : hasil) {
                sb.append(String.format("%02x", b & 0xff));
            }

            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 tidak tersedia", e
            );
        }
    }

    public static boolean cocok(
            String salt,
            String password,
            String hashTersimpan) {

        return MessageDigest.isEqual(
                hash(salt, password)
                        .getBytes(StandardCharsets.UTF_8),
                hashTersimpan
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    public static boolean validasiPassword(
            String password) {

        return password != null
                && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static String pesanValidasiPassword() {
        return "Password minimal "
                + MIN_PASSWORD_LENGTH + " karakter!";
    }
}