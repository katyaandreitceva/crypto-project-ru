package cipher;

import java.util.Arrays;

/**
 * Перестановка по матрице для русского текста:
 * текст записывается построчно в таблицу шириной n (длина ключа из букв А–Я),
 * недостающие ячейки в конце дополняются символом «Я», затем столбцы считываются
 * в алфавитном порядке букв ключа. При расшифровке хвостовые символы дополнения «Я»
 * автоматически отбрасываются.
 */
public final class MatrixTranspositionCipher implements Cipher {

    private static final char PAD_CHAR = 'Я';

    @Override
    public String name() {
        return "Перестановка по матрице";
    }

    @Override
    public String encrypt(String text, String key) {
        int[] order = columnOrder(key);
        int n = order.length;
        StringBuilder t = new StringBuilder(Text.normalize(text));
        if (t.length() == 0) {
            return "";
        }
        while (t.length() % n != 0) {
            t.append(PAD_CHAR);
        }
        int rows = t.length() / n;

        StringBuilder out = new StringBuilder(t.length());
        for (int col : order) {
            for (int r = 0; r < rows; r++) {
                out.append(t.charAt(r * n + col));
            }
        }
        return out.toString();
    }

    @Override
    public String decrypt(String text, String key) {
        int[] order = columnOrder(key);
        int n = order.length;
        String c = Text.normalize(text);
        if (c.isEmpty()) {
            return "";
        }
        if (c.length() % n != 0) {
            throw new IllegalArgumentException("Длина шифртекста не кратна длине ключа");
        }
        int rows = c.length() / n;

        char[] grid = new char[c.length()];
        for (int i = 0; i < n; i++) {
            int col = order[i];
            for (int r = 0; r < rows; r++) {
                grid[r * n + col] = c.charAt(i * rows + r);
            }
        }
        int end = grid.length;
        while (end > 0 && grid[end - 1] == PAD_CHAR) {
            end--;
        }
        return new String(grid, 0, end);
    }

    /** order[i] — номер столбца, который идёт i-м по алфавиту букв ключа. */
    static int[] columnOrder(String key) {
        String k = Text.normalize(key);
        if (k.isEmpty()) {
            throw new IllegalArgumentException("Ключ должен содержать русские буквы (А–Я)");
        }
        Integer[] idx = new Integer[k.length()];
        for (int i = 0; i < idx.length; i++) {
            idx[i] = i;
        }
        Arrays.sort(idx, (a, b) -> k.charAt(a) != k.charAt(b)
                ? Character.compare(k.charAt(a), k.charAt(b))
                : Integer.compare(a, b));
        return Arrays.stream(idx).mapToInt(Integer::intValue).toArray();
    }
}
