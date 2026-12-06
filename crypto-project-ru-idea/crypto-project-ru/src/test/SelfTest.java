package test;

import analysis.CryptoAnalyzer;
import analysis.Demo;
import cipher.AtbashCipher;
import cipher.CaesarCipher;
import cipher.MatrixTranspositionCipher;
import cipher.Text;
import cipher.VigenereCipher;
import vault.PasswordGenerator;
import vault.PasswordVault;
import vault.PasswordVault.Entry;

import java.nio.file.Files;
import java.nio.file.Path;

/** Самопроверка без внешних фреймворков на русском языке. */
public final class SelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
            System.out.println("ПРОВАЛ: " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        CaesarCipher caesar = new CaesarCipher();
        VigenereCipher vig = new VigenereCipher();
        MatrixTranspositionCipher matrix = new MatrixTranspositionCipher();
        AtbashCipher atbash = new AtbashCipher();
        String plain = Text.normalize(Demo.SAMPLE);

        check("Цезарь: ПРИВЕТ +3 = ТУЛЕХВ", caesar.encrypt("Привет", "3").equals("ТУЛЕХВ"));
        check("Цезарь: обратимость", caesar.decrypt(caesar.encrypt(plain, "11"), "11").equals(plain));
        check("Виженер: обратимость", vig.decrypt(vig.encrypt(plain, "СЕКРЕТ"), "СЕКРЕТ").equals(plain));
        check("Атбаш: АБВ -> ЯЮЭ", atbash.encrypt("абв", "").equals("ЯЮЭ"));
        check("Атбаш: двойное применение", atbash.decrypt(atbash.encrypt(plain, ""), "").equals(plain));
        String m = matrix.decrypt(matrix.encrypt(plain, "КЛЮЧ"), "КЛЮЧ");
        check("Матрица: обратимость", m.startsWith(plain) && m.length() - plain.length() < 5);

        check("Взлом Цезаря: сдвиг 7 найден",
                CryptoAnalyzer.bestCaesarShift(caesar.encrypt(plain, "7")) == 7);
        check("Взлом Виженера: текст восстановлен",
                CryptoAnalyzer.crackVigenere(vig.encrypt(plain, "СЕКРЕТ"), 10).plaintext().equals(plain));

        Path dir = Files.createTempDirectory("vault-ru-test");
        Path file = dir.resolve("vault.dat");
        PasswordVault v = PasswordVault.open(file, "мастер-пароль".toCharArray());
        v.put("example.ru", "иван", "Секрет!123");
        v.save();

        PasswordVault again = PasswordVault.open(file, "мастер-пароль".toCharArray());
        check("Хранилище: запись читается",
                again.get("example.ru").map(Entry::password).orElse("").equals("Секрет!123"));

        boolean rejected = false;
        try {
            PasswordVault.open(file, "неверный".toCharArray());
        } catch (SecurityException e) {
            rejected = true;
        }
        check("Хранилище: неверный пароль отклоняется", rejected);

        PasswordGenerator gen = new PasswordGenerator();
        String p = gen.generate(16, true);
        check("Генератор: длина 16", p.length() == 16);
        check("Генератор: энтропия > 90 бит", PasswordGenerator.estimate(p) > 90);

        Files.deleteIfExists(file);
        Files.deleteIfExists(dir);

        System.out.println("\nПройдено: " + passed + ", провалено: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
