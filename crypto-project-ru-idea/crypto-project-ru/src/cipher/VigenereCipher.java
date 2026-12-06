package cipher;

/** Шифр Виженера для русского алфавита (ключ — русское слово или фраза из букв А–Я). */
public final class VigenereCipher implements Cipher {

    @Override
    public String name() {
        return "Виженер";
    }

    @Override
    public String encrypt(String text, String key) {
        return process(text, key, 1);
    }

    @Override
    public String decrypt(String text, String key) {
        return process(text, key, -1);
    }

    private static String process(String text, String key, int dir) {
        String k = Text.normalize(key);
        if (k.isEmpty()) {
            throw new IllegalArgumentException("Ключ Виженера должен содержать русские буквы (А–Я)");
        }
        String t = Text.normalize(text);
        StringBuilder sb = new StringBuilder(t.length());
        for (int i = 0; i < t.length(); i++) {
            int s = Text.toIndex(k.charAt(i % k.length()));
            int idx = Text.toIndex(t.charAt(i)) + dir * s;
            sb.append(Text.toChar(idx));
        }
        return sb.toString();
    }
}
