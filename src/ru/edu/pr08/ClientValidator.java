package ru.edu.pr08;

public final class ClientValidator {
    public void validate(ClientRecord record, int lineNumber) {
        String prefix = "строка " + lineNumber + ": ";
        if (record == null) throw new IllegalArgumentException(prefix + "запись отсутствует");
        String inn = record.inn();
        if (inn == null || !inn.matches("[0-9]+")) {
            throw new IllegalArgumentException(prefix + "ИНН должен содержать только цифры");
        }
        if (inn.length() != 10 && inn.length() != 12) {
            throw new IllegalArgumentException(prefix + "ИНН должен содержать 10 или 12 цифр");
        }
        if (record.name() == null || record.name().isBlank()) {
            throw new IllegalArgumentException(prefix + "имя не заполнено");
        }
        String email = record.email();
        if (email == null || email.indexOf('@') < 0) {
            throw new IllegalArgumentException(prefix + "email должен содержать @");
        }
        int at = email.indexOf('@');
        if (at != email.lastIndexOf('@')) {
            throw new IllegalArgumentException(prefix + "email должен содержать один @");
        }
        if (at == 0) throw new IllegalArgumentException(prefix + "email: пустая левая часть");
        if (at == email.length() - 1) throw new IllegalArgumentException(prefix + "email: пустая правая часть");
        for (String field : new String[]{inn, record.name(), email}) {
            if (!field.equals(field.strip())) throw new IllegalArgumentException(prefix + "пробелы по краям поля");
        }
    }
}
