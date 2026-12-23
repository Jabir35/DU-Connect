package duconnect.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Shared encoding helpers for pipe-delimited persistence records. */
public final class FileLineCodec {

    private FileLineCodec() {
    }

    public static String encode(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null.");
        }
        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8)
        );
    }

    public static String decode(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Encoded value cannot be null.");
        }
        return new String(Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8);
    }
}
