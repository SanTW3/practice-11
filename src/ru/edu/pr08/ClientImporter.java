package ru.edu.pr08;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ClientImporter {
    private final ClientParser parser = new ClientParser();
    private final ClientValidator validator = new ClientValidator();

    public ImportResult importFromFile(Path path) throws IOException {
        int accepted = 0;
        List<String> errors = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            reader.readLine(); // The first physical line is the header.
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try {
                    ClientRecord record = parser.parse(line, lineNumber);
                    if (record == null) continue;
                    validator.validate(record, lineNumber);
                    if (!seen.add(record.inn())) {
                        skipped.add(record.inn());
                        continue;
                    }
                    accepted++;
                } catch (IllegalArgumentException e) {
                    errors.add(e.getMessage());
                }
            }
        }
        return new ImportResult(accepted, errors.size(), errors, skipped);
    }

    public List<String> addSkippedDuplicates(ImportResult result) {
        if (result == null) throw new IllegalArgumentException("result is null");
        return List.copyOf(result.skippedDuplicates());
    }
}
