package app;

import analysis.CryptoAnalyzer;
import cipher.AtbashCipher;
import cipher.Cipher;
import cipher.CaesarCipher;
import cipher.MatrixTranspositionCipher;
import cipher.VigenereCipher;
import vault.PasswordGenerator;
import vault.PasswordVault;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public final class Main {

    private static final BufferedReader IN =
            new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private static final List<Cipher> CIPHERS = List.of(
            new CaesarCipher(), new VigenereCipher(),
            new MatrixTranspositionCipher(), new AtbashCipher());
    private static final Path VAULT_FILE = Path.of("vault.dat");
    private static final PasswordGenerator GEN = new PasswordGenerator();

    public static void main(String[] args) {
        System.out.flush();
        while (true) {
            System.out.println("\n=== Шифровальщик и менеджер паролей (русский алфавит А–Я) ===");
            System.out.println("1. Шифрование и расшифровка");
            System.out.println("2. Криптоанализ (взлом Цезаря и Виженера)");
            System.out.println("3. Менеджер паролей");
            System.out.println("4. Генератор паролей и оценка стойкости");
            System.out.println("0. Выход");
            System.out.flush();
            try {
                switch (ask("> ")) {
                    case "1" -> cipherMenu();
                    case "2" -> analysisMenu();
                    case "3" -> vaultMenu();
                    case "4" -> generatorMenu();
                    case "0" -> {
                        System.out.println("Выход из программы.");
                        System.out.flush();
                        return;
                    }
                    default -> System.out.println("Нет такого пункта");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
            System.out.flush();
        }
    }

    private static void cipherMenu() throws Exception {
        for (int i = 0; i < CIPHERS.size(); i++) {
            System.out.println((i + 1) + ". " + CIPHERS.get(i).name());
        }
        int idx = askInt("Выберите шифр (1-" + CIPHERS.size() + "): ") - 1;
        if (idx < 0 || idx >= CIPHERS.size()) {
            System.out.println("Неверный номер шифра.");
            return;
        }
        Cipher c = CIPHERS.get(idx);
        String key = "";
        if (c instanceof CaesarCipher) {
            key = ask("Ключ (целое число, например 3): ");
        } else if (c instanceof VigenereCipher || c instanceof MatrixTranspositionCipher) {
            key = ask("Ключ (русское слово из букв А–Я, например КЛЮЧ): ");
        }
        String mode = ask("1 — зашифровать, 2 — расшифровать: ");
        boolean encrypt = "1".equals(mode);
        if (!encrypt && !"2".equals(mode)) {
            System.out.println("Неверный режим (нужно 1 или 2).");
            return;
        }
        String text = ask("Текст на русском языке: ");
        String result = encrypt ? c.encrypt(text, key) : c.decrypt(text, key);
        if (result.isEmpty()) {
            System.out.println("Результат пуст: введённая строка не содержит букв русского алфавита А–Я.");
        } else {
            System.out.println("Результат: " + result);
        }
        System.out.flush();
    }

    private static void analysisMenu() throws Exception {
        System.out.println("1. Взлом шифра Цезаря");
        System.out.println("2. Взлом шифра Виженера");
        String mode = ask("> ");
        String text = ask("Шифртекст (русские буквы А–Я, для Виженера желательно 150+ букв): ");
        if ("1".equals(mode)) {
            int k = CryptoAnalyzer.bestCaesarShift(text);
            String plain = new CaesarCipher().decrypt(text, String.valueOf(k));
            System.out.println("Найденный сдвиг: " + k);
            System.out.println("Открытый текст: " + plain);
        } else if ("2".equals(mode)) {
            var r = CryptoAnalyzer.crackVigenere(text, 12);
            System.out.println("Найденный ключ: " + r.key());
            System.out.println("Открытый текст: " + r.plaintext());
        } else {
            System.out.println("Неверный пункт.");
        }
        System.out.flush();
    }

    private static void vaultMenu() throws Exception {
        char[] master = ask("Мастер-пароль: ").toCharArray();
        PasswordVault vault = PasswordVault.open(VAULT_FILE, master);
        Arrays.fill(master, '\0');

        while (true) {
            System.out.println("\n-- Хранилище (" + VAULT_FILE + ") --");
            System.out.println("1. Добавить  2. Найти  3. Список сайтов  4. Удалить  0. Назад");
            switch (ask("> ")) {
                case "1" -> {
                    String site = ask("Сайт: ");
                    String login = ask("Логин: ");
                    String pwd = ask("Пароль (пусто — сгенерировать): ");
                    if (pwd.isEmpty()) {
                        pwd = GEN.generate(16, true);
                        System.out.println("Сгенерирован пароль: " + pwd);
                    }
                    vault.put(site, login, pwd);
                    vault.save();
                    System.out.println("Сохранено.");
                }
                case "2" -> vault.get(ask("Сайт: ")).ifPresentOrElse(
                        e -> System.out.println("Логин: " + e.login() + "\nПароль: " + e.password()),
                        () -> System.out.println("Не найдено"));
                case "3" -> vault.all().forEach(e -> System.out.println(e.site() + " — " + e.login()));
                case "4" -> {
                    if (vault.remove(ask("Сайт: "))) {
                        vault.save();
                        System.out.println("Удалено.");
                    } else {
                        System.out.println("Не найдено");
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("Нет такого пункта");
            }
            System.out.flush();
        }
    }

    private static void generatorMenu() throws Exception {
        System.out.println("1. Сгенерировать пароль");
        System.out.println("2. Оценить свой пароль");
        String mode = ask("> ");
        if ("2".equals(mode)) {
            String mine = ask("Пароль для оценки: ");
            double bits = PasswordGenerator.estimate(mine);
            System.out.printf("Энтропия: %.1f бит (%s)%n", bits, PasswordGenerator.strength(bits));
            return;
        }
        int len = askInt("Длина (не меньше 8): ");
        String ans = ask("Добавить спецсимволы? (д/н): ");
        boolean symbols = "д".equalsIgnoreCase(ans) || "y".equalsIgnoreCase(ans);
        String pwd = GEN.generate(len, symbols);
        double bits = PasswordGenerator.entropyBits(len, PasswordGenerator.poolSize(symbols));
        System.out.println("Пароль: " + pwd);
        System.out.printf("Энтропия: %.1f бит (%s)%n", bits, PasswordGenerator.strength(bits));
        System.out.flush();
    }

    private static String ask(String prompt) throws Exception {
        System.out.print(prompt);
        System.out.flush();
        String line = IN.readLine();
        return line == null ? "0" : line.trim();
    }

    private static int askInt(String prompt) throws Exception {
        return Integer.parseInt(ask(prompt));
    }
}
