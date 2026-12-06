package analysis;

import cipher.CaesarCipher;
import cipher.Text;
import cipher.VigenereCipher;

/** Криптоанализ русского текста: критерий хи-квадрат и индекс совпадений. */
public final class CryptoAnalyzer {

    private static final int M = Text.ALPHABET_SIZE;

    /** Частоты букв русского языка (А..Я, 32 буквы, Ё -> Е) в процентах. */
    private static final double[] RU_FREQ = {
        8.01, 1.59, 4.54, 1.70, 8.45, 0.94, 1.65, 9.47, 7.35, 1.21, 3.49, 4.40, 3.21,
        6.70, 10.97, 2.81, 4.73, 5.47, 6.26, 2.62, 0.14, 0.97, 0.48, 1.44, 0.73, 0.36,
        0.04, 1.90, 1.74, 0.32, 0.64, 2.01
    };

    /** Эталонный индекс совпадений для связного русского текста (32 буквы). */
    private static final double RU_IC = 0.0553;

    public record CrackResult(String key, String plaintext) {}

    private CryptoAnalyzer() {}

    /** Взлом шифра Цезаря: перебираем 32 сдвига и выбираем минимальный хи-квадрат. */
    public static int bestCaesarShift(String cipherText) {
        CaesarCipher caesar = new CaesarCipher();
        int best = 0;
        double bestScore = Double.MAX_VALUE;
        for (int k = 0; k < M; k++) {
            double score = chiSquared(caesar.decrypt(cipherText, String.valueOf(k)));
            if (score < bestScore) {
                bestScore = score;
                best = k;
            }
        }
        return best;
    }

    /**
     * Взлом шифра Виженера:
     * 1) длина ключа оценивается по индексу совпадений;
     * 2) каждый столбец взламывается как шифр Цезаря.
     */
    public static CrackResult crackVigenere(String cipherText, int maxKeyLength) {
        String c = Text.normalize(cipherText);
        if (c.isEmpty()) {
            return new CrackResult("", "");
        }
        int safeMax = Math.max(1, Math.min(maxKeyLength, Math.max(1, c.length() / 2)));
        int len = estimateKeyLength(c, safeMax);

        StringBuilder key = new StringBuilder(len);
        for (int j = 0; j < len; j++) {
            int shift = bestCaesarShift(column(c, j, len));
            key.append(Text.toChar(shift));
        }
        String plain = new VigenereCipher().decrypt(c, key.toString());
        return new CrackResult(key.toString(), plain);
    }

    static double chiSquared(String s) {
        if (s.isEmpty()) {
            return Double.MAX_VALUE;
        }
        int[] cnt = new int[M];
        for (int i = 0; i < s.length(); i++) {
            cnt[Text.toIndex(s.charAt(i))]++;
        }
        double chi = 0.0;
        for (int i = 0; i < M; i++) {
            double expected = Math.max(0.01, RU_FREQ[i] / 100.0 * s.length());
            chi += Math.pow(cnt[i] - expected, 2) / expected;
        }
        return chi;
    }

    static double indexOfCoincidence(String s) {
        int n = s.length();
        if (n < 2) {
            return 0.0;
        }
        int[] cnt = new int[M];
        for (int i = 0; i < n; i++) {
            cnt[Text.toIndex(s.charAt(i))]++;
        }
        long sum = 0;
        for (int c : cnt) {
            sum += (long) c * (c - 1);
        }
        return sum / (double) n / (n - 1);
    }

    static int estimateKeyLength(String c, int maxLen) {
        int best = 1;
        double bestDiff = Double.MAX_VALUE;
        for (int len = 1; len <= maxLen; len++) {
            double sum = 0.0;
            for (int j = 0; j < len; j++) {
                sum += indexOfCoincidence(column(c, j, len));
            }
            double diff = Math.abs(sum / len - RU_IC);
            if (diff < bestDiff) {
                bestDiff = diff;
                best = len;
            }
        }
        return best;
    }

    private static String column(String s, int start, int step) {
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < s.length(); i += step) {
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }
}
