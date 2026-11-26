package ru.edu.pr08;

public final class ClientParser {
    public ClientRecord parse(String line, int lineNumber) {
        if (line == null) throw new IllegalArgumentException("строка " + lineNumber + ": null");
        if (line.isBlank() || line.startsWith("#")) return null;
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("строка " + lineNumber + ": ожидается 3 поля");
        }
        for (String field : parts) {
            if (!field.equals(field.strip())) {
                throw new IllegalArgumentException("строка " + lineNumber + ": пробелы по краям поля");
            }
        }
        return new ClientRecord(parts[0], parts[1], parts[2]);
    }
}
