package analysis;

import cipher.CaesarCipher;
import cipher.Text;
import cipher.VigenereCipher;

import java.util.Random;

/** Демонстрация взлома 50 случайных русских фрагментов текста. */
public final class Demo {

    public static final String SAMPLE =
        "В одном большом городе жили люди, которые каждый день искали простые ответы " +
        "на сложные вопросы. Они строили мосты, писали книги, изучали звезды и спорили " +
        "о будущем технологий. Постепенно стало ясно, что настоящая надежность рождается " +
        "там, где сочетаются внимательность, точность расчетов и проверка каждого шага " +
        "на практике. Даже самый красивый замысел требует аккуратной реализации и " +
        "устойчивой работы в реальных условиях.";

    public static void main(String[] args) {
        final int total = 50;
        final int length = 220;
        Random rnd = new Random();
        CaesarCipher caesar = new CaesarCipher();
        VigenereCipher vigenere = new VigenereCipher();
        int caesarOk = 0;
        int vigenereOk = 0;

        for (int i = 0; i < total; i++) {
            String plain = sample(rnd, length);

            String c1 = caesar.encrypt(plain, String.valueOf(rnd.nextInt(Text.ALPHABET_SIZE)));
            int k = CryptoAnalyzer.bestCaesarShift(c1);
            if (caesar.decrypt(c1, String.valueOf(k)).equals(plain)) {
                caesarOk++;
            }

            String key = randomKey(rnd, 3 + rnd.nextInt(5));
            String c2 = vigenere.encrypt(plain, key);
            if (CryptoAnalyzer.crackVigenere(c2, 10).plaintext().equals(plain)) {
                vigenereOk++;
            }
        }

        System.out.printf("Шифр Цезаря:  взломано %d из %d (%.0f%%)%n",
                caesarOk, total, 100.0 * caesarOk / total);
        System.out.printf("Шифр Виженера: взломано %d из %d (%.0f%%)%n",
                vigenereOk, total, 100.0 * vigenereOk / total);
    }

    static String sample(Random rnd, int len) {
        String s = Text.normalize(SAMPLE);
        int start = rnd.nextInt(s.length());
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(s.charAt((start + i) % s.length()));
        }
        return sb.toString();
    }

    static String randomKey(Random rnd, int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(Text.toChar(rnd.nextInt(Text.ALPHABET_SIZE)));
        }
        return sb.toString();
    }
}
