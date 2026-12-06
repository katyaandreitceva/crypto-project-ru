package cipher;

/** Шифр Цезаря для русского алфавита (сдвиг по модулю 32). */
public final class CaesarCipher implements Cipher {

    @Override
    public String name() {
        return "Цезарь";
    }

    @Override
    public String encrypt(String text, String key) {
        return shift(text, parseShift(key));
    }

    @Override
    public String decrypt(String text, String key) {
        return shift(text, -parseShift(key));
    }

    private static int parseShift(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Ключ Цезаря — целое число");
        }
        try {
            return Math.floorMod(Integer.parseInt(key.trim()), Text.ALPHABET_SIZE);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ключ Цезаря — целое число");
        }
    }

    static String shift(String text, int s) {
        String norm = Text.normalize(text);
        StringBuilder sb = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            int idx = Text.toIndex(norm.charAt(i)) + s;
            sb.append(Text.toChar(idx));
        }
        return sb.toString();
    }
}
