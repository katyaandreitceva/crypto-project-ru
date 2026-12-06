# Шифровальщик и менеджер паролей

Учебный программный комплекс на языке **Java (JDK 17+)**, включающий классические алгоритмы шифрования, статистический криптоанализ, генератор паролей с оценкой энтропии и защищённое локальное хранилище паролей.

## Структура проекта

```text
crypto-project-ru/
├── .idea/
│   └── workspace.xml                    # Конфигурация запуска Main с -Dfile.encoding=UTF-8
├── crypto-project.iml
└── src/
    ├── app/
    │   └── Main.java                      # Консольное меню (UTF-8, BufferedReader)
    ├── cipher/
    │   ├── Cipher.java                    # Общий интерфейс шифров
    │   ├── Text.java                      # Нормализация текста
    │   ├── CaesarCipher.java              # Шифр Цезаря
    │   ├── VigenereCipher.java            # Шифр Виженера
    │   ├── MatrixTranspositionCipher.java # Матричная перестановка с дополнением и снятием 'Я'
    │   └── AtbashCipher.java              # Шифр Атбаш
    ├── analysis/
    │   ├── CryptoAnalyzer.java            # Взлом Цезаря (χ²) и Виженера (индекс совпадений)
    │   └── Demo.java                      # Эксперимент на 50 случайных фрагментах текста
    ├── vault/
    │   ├── PasswordVault.java             # Хранилище (PBKDF2WithHmacSHA256 + AES/GCM/NoPadding)
    │   └── PasswordGenerator.java         # Генератор паролей и оценка энтропии
    └── test/
        └── SelfTest.java                  # Набор модульных и интеграционных проверок
```

## Запуск в IntelliJ IDEA

1. В IntelliJ IDEA выберите **File → Open...** и укажите папку проекта `crypto-project-ru` (внутри которой лежат `.idea/`, `crypto-project.iml` и `src/`).
2. Убедитесь, что в настройках проекта выбран **JDK 17** или новее (**File → Project Structure → Project**).
3. Выберите нужный класс и нажмите **Run** (`Shift+F10`):
   * `app.Main` — основное консольное меню;
   * `analysis.Demo` — демонстрация взлома на 50 фрагментах текста;
   * `test.SelfTest` — запуск самопроверок.

## Запуск из терминала (командной строки)

Перейдите в корневую папку проекта `crypto-project-ru` и выполните следующие команды.

### 1. Компиляция исходного кода

**Linux / macOS:**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

**Windows (PowerShell):**

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
Get-ChildItem -Path src -Filter "*.java" -Recurse | ForEach-Object { $_.FullName } > sources.txt
javac -encoding UTF-8 -d out "@sources.txt"
Remove-Item sources.txt
```

### 2. Запуск основного приложения

```bash
java -Dfile.encoding=UTF-8 -cp out app.Main
```

### 3. Запуск самопроверки (`SelfTest`) и демонстрации (`Demo`)

```bash
java -Dfile.encoding=UTF-8 -cp out test.SelfTest
java -Dfile.encoding=UTF-8 -cp out analysis.Demo
```

## Особенности работы алгоритмов

* **Нормализация текста (`Text.normalize`):** символы приводятся к верхнему регистру, `Ё` заменяется на `Е`, а посторонние знаки, пробелы, цифры и символы вне рабочего алфавита отбрасываются.
* **Перестановка по матрице (`MatrixTranspositionCipher`):** при шифровании открытый текст записывается построчно в таблицу шириной по длине нормализованного ключа и при необходимости дополняется символом `'Я'`. При расшифровании столбцы считываются в алфавитном порядке букв ключа, таблица восстанавливается, а хвостовые символы дополнения `'Я'` автоматически удаляются.
* **Хранилище паролей (`PasswordVault`):** при сохранении создаётся файл `vault.dat` с 16-байтной солью, 12-байтным вектором инициализации `IV` и зашифрованным блоком `AES/GCM/NoPadding` (ключ выводится через `PBKDF2WithHmacSHA256`, `210 000` итераций).
* **Генератор паролей (`PasswordGenerator`):** формирует пароли длиной от 8 символов на базе `SecureRandom` и оценивает их стойкость по формуле энтропии $H = L \cdot \log_2(N)$.
