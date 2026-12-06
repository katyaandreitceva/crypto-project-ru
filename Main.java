import java.util.Scanner;

public class Main {
    private static final String ALPHABET = "АБВГДЕЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";
    private static final double TARGET_IC = 0.0553;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("=== crypto-project-ru: консольное меню ===");
            System.out.println("1. Шифрование и расшифровка (сдвиг Цезаря с нормализацией)");
            System.out.println("2. Криптоанализ текста (индекс совпадений IC)");
            System.out.println("3. Оценка энтропии пароля");
            System.out.println("4. Запуск самопроверки (SelfTest)");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine().trim();
            if ("0".equals(choice)) {
                System.out.println("Работа завершена.");
                break;
            }

            switch (choice) {
                case "1" -> {
                    System.out.print("Введите текст: ");
                    String text = scanner.nextLine();
                    System.out.print("Введите сдвиг (целое число, например 3 или -3): ");
                    int shift = Integer.parseInt(scanner.nextLine().trim());
                    String encrypted = caesarShift(text, shift);
                    String decrypted = caesarShift(encrypted, -shift);
                    System.out.println("Зашифровано: " + encrypted);
                    System.out.println("Расшифровано: " + decrypted);
                }
                case "2" -> {
                    System.out.print("Введите текст для анализа: ");
                    String sample = scanner.nextLine();
                    double ic = indexOfCoincidence(sample);
                    System.out.printf("Индекс совпадений (IC): %.4f (ориентир русского текста ~ %.4f)%n",
                            ic, TARGET_IC);
                }
                case "3" -> {
                    System.out.print("Длина пароля (рекомендуется от 8): ");
                    int length = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Размер алфавита символов (например, 62): ");
                    int poolSize = Integer.parseInt(scanner.nextLine().trim());
                    double entropy = passwordEntropyBits(length, poolSize);
                    System.out.printf("Оценка энтропии: %.2f бит%n", entropy);
                }
                case "4" -> SelfTest.runAll();
                default -> System.out.println("Неизвестный пункт, попробуйте снова.");
            }
        }
    }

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

    public static String caesarShift(String text, int shift) {
        String norm = normalize(text);
        int n = ALPHABET.length();
        StringBuilder out = new StringBuilder(norm.length());
        for (int i = 0; i < norm.length(); i++) {
            int idx = ALPHABET.indexOf(norm.charAt(i));
            int nextIdx = Math.floorMod(idx + shift, n);
            out.append(ALPHABET.charAt(nextIdx));
        }
        return out.toString();
    }

    public static double indexOfCoincidence(String text) {
        String norm = normalize(text);
        int total = norm.length();
        if (total < 2) {
            return 0.0;
        }
        int[] counts = new int[ALPHABET.length()];
        for (int i = 0; i < total; i++) {
            counts[ALPHABET.indexOf(norm.charAt(i))]++;
        }
        double numerator = 0.0;
        for (int count : counts) {
            numerator += (double) count * (count - 1);
        }
        return numerator / ((double) total * (total - 1));
    }

    public static double passwordEntropyBits(int length, int poolSize) {
        if (length <= 0 || poolSize <= 1) {
            return 0.0;
        }
        return length * (Math.log(poolSize) / Math.log(2.0));
    }
}

class SelfTest {
    static void runAll() {
        String enc = Main.caesarShift("Ёжик, привет!", 5);
        String dec = Main.caesarShift(enc, -5);
        if (!"ЕЖИКПРИВЕТ".equals(dec)) {
            throw new AssertionError("Ошибка обратимости шифра: получено " + dec);
        }
        double ic = Main.indexOfCoincidence("ПРИВЕТМИР");
        if (ic < 0.0 || ic > 1.0) {
            throw new AssertionError("Некорректный индекс совпадений: " + ic);
        }
        double entropy = Main.passwordEntropyBits(12, 62);
        if (entropy <= 0.0) {
            throw new AssertionError("Некорректная энтропия пароля: " + entropy);
        }
        System.out.println("SelfTest прошёл успешно.");
    }
}
