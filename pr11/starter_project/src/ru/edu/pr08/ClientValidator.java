package ru.edu.pr08;

import java.util.ArrayList;
import java.util.List;

public class ClientValidator {
    // Параметр Варианта 2: максимальная длина наименования клиента в строке
    public static final int MAX_NAME_LENGTH = 15;

    public List<String> validate(ClientDraft d) {
        List<String> errors = new ArrayList<>();
        if (d == null) {
            errors.add("Запись клиента отсутствует");
            return errors;
        }

        // 1. Проверка ИНН: ровно 10 или 12 цифр
        if (d.inn() == null || !d.inn().matches("\\d{10}|\\d{12}")) {
            errors.add("ИНН должен содержать 10 или 12 цифр");
        }

        // 2. Проверка наименования: непустое и не длиннее 15 символов (Вариант 2)
        if (d.name() == null || d.name().isBlank()) {
            errors.add("Наименование клиента не может быть пустым");
        } else if (d.name().length() > MAX_NAME_LENGTH) {
            errors.add("Длина наименования превышает " + MAX_NAME_LENGTH + " символов");
        }

        // 3. Проверка email: один символ '@' и непустые части слева и справа
        if (!isValidEmail(d.email())) {
            errors.add("Некорректный email");
        }

        return errors;
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank() || email.contains(" ")) {
            return false;
        }
        int firstAt = email.indexOf('@');
        int lastAt = email.lastIndexOf('@');
        return firstAt > 0 && firstAt == lastAt && firstAt < email.length() - 1;
    }
}
