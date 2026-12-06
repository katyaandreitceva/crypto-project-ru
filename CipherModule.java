// Единый контракт для шифров
public interface Cipher {
    String encrypt(String text, String key);
    String decrypt(String text, String key);
}

// Нормализация русского текста по 32-буквенному алфавиту (без «Ё» -> приводится к «Е»)
public final class Text {
    public static final String ALPHABET = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";

    private Text() {}

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String upper = input.toUpperCase().replace('Ё', 'Е');
        StringBuilder sb = new StringBuilder(upper.length());
        for (int i = 0; i < upper.length(); i++) {
            char ch = upper.charAt(i);
            if (ALPHABET.indexOf(ch) >= 0) {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}

// Шифр Цезаря с корректным остатком для отрицательных сдвигов через Math.floorMod
public class CaesarCipher implements Cipher {
    @Override
    public String encrypt(String text, String key) {
        int shift = Integer.parseInt(key.trim());
        String norm = Text.normalize(text);
        int n = Text.ALPHABET.length();
        StringBuilder out = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            int idx = Text.ALPHABET.indexOf(norm.charAt(i));
            int nextIdx = Math.floorMod(idx + shift, n);
            out.append(Text.ALPHABET.charAt(nextIdx));
        }
        return out.toString();
    }

    @Override
    public String decrypt(String text, String key) {
        int shift = Integer.parseInt(key.trim());
        return encrypt(text, Integer.toString(-shift));
    }
}
