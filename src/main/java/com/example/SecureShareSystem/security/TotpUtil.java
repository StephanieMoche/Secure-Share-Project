package com.example.SecureShareSystem.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;

public class TotpUtil {

        private static final int SECRET_BYTE_LENGTH = 20; // 160-bit secret
        private static final SecureRandom RANDOM = new SecureRandom();
        private static final long TIME_STEP_SECONDS = 30L;
        private static final int OTP_DIGITS = 6;

        // Generate a secret, store in DB (Base64Url-encoded)
        public static String generateSecret() {
            byte[] bytes = new byte[SECRET_BYTE_LENGTH];
            RANDOM.nextBytes(bytes);
            return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        }

        private static byte[] decodeSecret(String base64Url) {
            return Base64.getUrlDecoder().decode(base64Url);
        }

        private static long getCurrentInterval() {
            return Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        }

        public static String generateCurrentNumber(String secret) {
            return generateNumberForInterval(secret, getCurrentInterval());
        }

        public static boolean verifyCode(String secret, String code, int window) {
            if (code == null || !code.matches("\\d{" + OTP_DIGITS + "}")) {
                return false; // reject malformed input
            }
            long current = getCurrentInterval();
            for (int i = -window; i <= window; i++) {
                if (generateNumberForInterval(secret, current + i).equals(code)) {
                    return true;
                }
            }
            return false;
        }

        private static String generateNumberForInterval(String secret, long interval) {
            try {
                byte[] key = decodeSecret(secret);
                byte[] data = new byte[8];
                long value = interval;
                for (int i = 8; i-- > 0; value >>>= 8) {
                    data[i] = (byte) (value & 0xFF);
                }

                Mac mac = Mac.getInstance("HmacSHA1");
                mac.init(new SecretKeySpec(key, "HmacSHA1"));
                byte[] hash = mac.doFinal(data);

                int offset = hash[hash.length - 1] & 0x0F;
                int binary =
                        ((hash[offset] & 0x7f) << 24) |
                                ((hash[offset + 1] & 0xff) << 16) |
                                ((hash[offset + 2] & 0xff) << 8) |
                                (hash[offset + 3] & 0xff);

                int otp = binary % (int) Math.pow(10, OTP_DIGITS);
                return String.format(Locale.US, "%0" + OTP_DIGITS + "d", otp);
            } catch (Exception e) {
                throw new IllegalStateException("Error generating TOTP", e);
            }
        }

}
