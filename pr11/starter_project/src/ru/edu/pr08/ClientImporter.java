package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ClientImporter {
 private final ClientCsvParser parser = new ClientCsvParser();
 private final ClientValidator validator = new ClientValidator();
 private final ClientRepository repository;

 public ClientImporter(ClientRepository r) {
  if (r == null) {
   throw new IllegalArgumentException("Репозиторий клиентов не может быть null");
  }
  this.repository = r;
 }

 public ImportResult importFile(Path path) throws IOException {
  if (path == null) {
   throw new IllegalArgumentException("Путь к файлу не может быть null");
  }

  ImportResult result = new ImportResult();

  // Ошибка открытия файла (IOException) не перехватывается здесь и прерывает импорт целиком
  try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
   String header = reader.readLine();
   if (header == null) {
    throw new IOException("Файл пуст и не содержит строку заголовка");
   }

   String line;
   int lineNumber = 1;
   while ((line = reader.readLine()) != null) {
    lineNumber++;
    // Локализация обработки каждой отдельной строки
    try {
     ClientDraft draft = parser.parse(line, lineNumber);
     List<String> validationErrors = validator.validate(draft);
     if (!validationErrors.isEmpty()) {
      result.addError(new ImportError(lineNumber, String.join("; ", validationErrors)));
      continue;
     }
     if (repository.findByInn(draft.inn()) != null) {
      result.addError(new ImportError(lineNumber, "Дубликат ИНН: " + draft.inn()));
      continue;
     }
     repository.save(new Client(draft.inn(), draft.name(), draft.email()));
     result.addAccepted();
    } catch (IllegalArgumentException e) {
     result.addError(new ImportError(lineNumber, e.getMessage()));
    }
   }
  }

  return result;
 }
}
