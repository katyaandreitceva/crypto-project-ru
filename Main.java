import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("=== crypto-project-ru: консольное меню ===");
            System.out.println("1. Шифры (Цезарь, Атбаш, Виженер, матричная перестановка)");
            System.out.println("2. Криптоанализ и проверка на 50 текстах (Demo)");
            System.out.println("3. Генератор паролей и хранилище (PasswordVault)");
            System.out.println("4. Самопроверка (SelfTest)");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine().trim();
            if ("0".equals(choice)) {
                System.out.println("Работа завершена.");
                break;
            }

            switch (choice) {
                case "1" -> System.out.println("Режим шифров: подключение модулей пакета cipher (будет обновляться).");
                case "2" -> System.out.println("Режим криптоанализа: подключение CryptoAnalyzer и Demo (будет обновляться).");
                case "3" -> System.out.println("Режим паролей и хранилища: подключение PasswordGenerator и PasswordVault (будет обновляться).");
                case "4" -> System.out.println("Запуск SelfTest: базовая проверка интерфейса (будет обновляться).");
                default -> System.out.println("Неизвестный пункт, попробуйте снова.");
            }
        }
    }
}
