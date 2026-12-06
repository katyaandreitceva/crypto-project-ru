package cipher;

/** Атбаш для русского алфавита: А↔Я, Б↔Ю и т. д. Ключ не требуется. */
public final class AtbashCipher implements Cipher {

    @Override
    public String name() {
        return "Атбаш";
    }

    @Override
    public String encrypt(String text, String key) {
        return mirror(text);
    }

    @Override
    public String decrypt(String text, String key) {
        return mirror(text);
    }

    private static String mirror(String text) {
        String norm = Text.normalize(text);
        StringBuilder sb = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            int mirroredIndex = (Text.ALPHABET_SIZE - 1) - Text.toIndex(norm.charAt(i));
            sb.append(Text.toChar(mirroredIndex));
        }
        return sb.toString();
    }
}
