package campusbank.atm.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PinHasher {
    /*
     * Hashing is used to convert plain text to cipher text..
     * for example
     * password - hello   equivalent "asdfsdrq23rasdfawfasdfaq432rasdfvasdfaqdfasdf243ewfasd"
     */

    private PinHasher() {
    }

    public static String sha256(String pin) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(pin.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}