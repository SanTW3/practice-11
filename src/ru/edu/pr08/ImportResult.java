package ru.edu.pr08;

import java.util.List;

public record ImportResult(int accepted, int rejected, List<String> errors, List<String> skippedDuplicates) {
    public ImportResult {
        if (accepted < 0 || rejected < 0 || errors == null || skippedDuplicates == null) {
            throw new IllegalArgumentException("invalid result");
        }
        errors = List.copyOf(errors);
        skippedDuplicates = List.copyOf(skippedDuplicates);
    }

    public ImportResult(int accepted, int rejected, List<String> errors) {
        this(accepted, rejected, errors, List.of());
    }
}
