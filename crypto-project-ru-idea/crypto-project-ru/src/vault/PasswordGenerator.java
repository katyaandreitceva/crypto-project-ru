package vault;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Генератор паролей на SecureRandom и оценка стойкости по энтропии. */
public final class PasswordGenerator {

    static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    static final String UPPER = LOWER.toUpperCase(Locale.ROOT);
    static final String DIGITS = "0123456789";
    static final String SYMBOLS = "!@#$%^&*()-_=+[]{};:,.<>?";

    private final SecureRandom rnd = new SecureRandom();

    public String generate(int length, boolean symbols) {
        if (length < 8) {
            throw new IllegalArgumentException("Минимальная длина пароля — 8 символов");
        }
        List<Character> out = new ArrayList<>();
        out.add(pick(LOWER));
        out.add(pick(UPPER));
        out.add(pick(DIGITS));
        if (symbols) {
            out.add(pick(SYMBOLS));
        }
        String pool = pool(symbols);
        while (out.size() < length) {
            out.add(pick(pool));
        }
        Collections.shuffle(out, rnd);

        StringBuilder sb = new StringBuilder(length);
        for (char ch : out) {
            sb.append(ch);
        }
        return sb.toString();
    }

    public static int poolSize(boolean symbols) {
        return pool(symbols).length();
    }

    public static double entropyBits(int length, int poolSize) {
        return length * Math.log(poolSize) / Math.log(2);
    }

    public static double estimate(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        int pool = 0;
        if (password.chars().anyMatch(c -> c >= 'a' && c <= 'z')) {
            pool += 26;
        }
        if (password.chars().anyMatch(c -> c >= 'A' && c <= 'Z')) {
            pool += 26;
        }
        if (password.chars().anyMatch(c -> c >= '0' && c <= '9')) {
            pool += 10;
        }
        if (password.chars().anyMatch(c -> SYMBOLS.indexOf(c) >= 0)) {
            pool += SYMBOLS.length();
        }
        return pool == 0 ? 0 : entropyBits(password.length(), pool);
    }

    public static String strength(double bits) {
        if (bits < 40) {
            return "слабый";
        }
        if (bits < 60) {
            return "средний";
        }
        if (bits < 80) {
            return "хороший";
        }
        return "сильный";
    }

    private char pick(String alphabet) {
        return alphabet.charAt(rnd.nextInt(alphabet.length()));
    }

    private static String pool(boolean symbols) {
        return LOWER + UPPER + DIGITS + (symbols ? SYMBOLS : "");
    }
}
