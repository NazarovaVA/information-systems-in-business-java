package ru.edu.pr08;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("Запуск проверок ПР11:");
        runChecks();
    }

    public static void runChecks() throws IOException {
        // 1. Проверка на открытом наборе data/sample.csv (2 валидные строки, 2 ошибочные)
        Path samplePath = Path.of("data", "sample.csv");
        if (Files.exists(samplePath)) {
            ClientRepository sampleRepo = new ClientRepository();
            ClientImporter sampleImporter = new ClientImporter(sampleRepo);
            ImportResult sampleRes = sampleImporter.importFile(samplePath);
            if (sampleRes.accepted() != 2 || sampleRes.errors().size() != 2) {
                throw new AssertionError("Неверный результат на sample.csv");
            }
            System.out.println("PASS: Импорт data/sample.csv выполнен (принято: 2, ошибок: 2)");
        }

        // Подготовка временного CSV для проверки всех граничных случаев
        Path tempCsv = Files.createTempFile("clients_test_", ".csv");
        try {
            List<String> lines = List.of(
                    "inn;name;email",
                    "7701234567;Alpha Tech Corp;office@alpha.ru",    // строка 2: ИНН 10 цифр + имя ровно 15 симв. (верхняя граница включена) -> PASS
                    "781234567890;Beta Inc;info@beta.com",          // строка 3: ИНН 12 цифр + имя 8 симв. -> PASS
                    "7709998887;Alpha Tech Group;test@alpha.ru",    // строка 4: имя 16 симв. > 15 (Вариант 2, превышение границы) -> ERROR
                    "7701234567;Duplicate LLC;dup@alpha.ru",        // строка 5: дубликат ИНН -> ERROR
                    ";Empty Inn;empty@alpha.ru",                    // строка 6: пустой ИНН -> ERROR
                    "7705554443;Bad Format;bad@@mail.ru",           // строка 7: два символа '@' -> ERROR
                    "7705554442;Broken Columns"                     // строка 8: неверное число столбцов -> ERROR
            );
            Files.write(tempCsv, lines, StandardCharsets.UTF_8);

            ClientRepository repo = new ClientRepository();
            ClientImporter importer = new ClientImporter(repo);
            ImportResult res = importer.importFile(tempCsv);

            // 2. Типовые значения и границы ИНН (10 и 12 цифр) + верхняя граница длины имени 15 (Вариант 2)
            if (res.accepted() != 2 || repo.findByInn("7701234567") == null || repo.findByInn("781234567890") == null) {
                throw new AssertionError();
            }
            System.out.println("PASS: Типовой импорт, ИНН 10/12 цифр и верхняя граница имени 15 симв. (Вариант 2) приняты");

            // 3. Превышение границы длины имени 16 символов (Вариант 2)
            if (res.errors().get(0).lineNumber() != 4) throw new AssertionError();
            System.out.println("PASS: Превышение длины наименования > 15 симв. (строка 4, Вариант 2) отклонено");

            // 4. Конфликт данных (дубликат ИНН)
            if (res.errors().get(1).lineNumber() != 5 || !repo.findByInn("7701234567").name().equals("Alpha Tech Corp")) {
                throw new AssertionError();
            }
            System.out.println("PASS: Дубликат ИНН (строка 5) отклонён без перезаписи исходного клиента");

            // 5. Пустое или отсутствующее значение (пустой ИНН)
            if (res.errors().get(2).lineNumber() != 6) throw new AssertionError();
            System.out.println("PASS: Пустое обязательное поле ИНН (строка 6) отклонено");

            // 6. Неверный формат данных (два '@' и неверное число столбцов)
            if (res.errors().size() != 5 || res.errors().get(3).lineNumber() != 7 || res.errors().get(4).lineNumber() != 8) {
                throw new AssertionError();
            }
            System.out.println("PASS: Ошибки формата email и структуры CSV (строки 7–8) локализованы, импорт не прервался");

            // 7. Ошибка открытия несуществующего файла прерывает импорт целиком
            try {
                importer.importFile(Path.of("non_existent_file_12345.csv"));
                throw new AssertionError("Ожидалось IOException");
            } catch (IOException e) {
                System.out.println("PASS: Ошибка открытия несуществующего файла корректно прерывает импорт (IOException)");
            }
        } finally {
            Files.deleteIfExists(tempCsv);
        }
    }
}
