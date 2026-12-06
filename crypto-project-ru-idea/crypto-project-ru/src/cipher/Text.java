package cipher;

import java.util.Locale;

/**
 * Утилита нормализации текста под русский алфавит (32 буквы: А–Я).
 * Буква «Ё» приводится к «Е», прочие символы (пробелы, знаки, цифры, латиница) отбрасываются.
 */
public final class Text {
    public static final int ALPHABET_SIZE = 32;

    private Text() {}

    public static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String upper = s.toUpperCase(Locale.forLanguageTag("ru")).replace('Ё', 'Е');
        StringBuilder sb = new StringBuilder(upper.length());
        for (int i = 0; i < upper.length(); i++) {
            char c = upper.charAt(i);
            if (c >= 'А' && c <= 'Я') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static int toIndex(char c) {
        return c - 'А';
    }

    public static char toChar(int index) {
        return (char) ('А' + Math.floorMod(index, ALPHABET_SIZE));
    }
}
