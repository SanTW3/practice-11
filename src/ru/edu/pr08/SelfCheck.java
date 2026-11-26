package ru.edu.pr08;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;

public final class SelfCheck {
    private static int passed, failed;
    interface Test { void run() throws Exception; }
    private static void check(String name, Test test) {
        try { test.run(); passed++; System.out.println("PASS " + name); }
        catch (Throwable e) { failed++; System.out.println("FAIL " + name + " " + e); }
    }
    private static void expect(boolean condition) {
        if (!condition) throw new AssertionError("unexpected result");
    }
    private static void error(Class<? extends Throwable> type, Test test) throws Exception {
        try { test.run(); }
        catch (Throwable e) { if (type.isInstance(e)) return; throw new AssertionError(e); }
        throw new AssertionError("exception expected");
    }
    private static void valid(String inn, String email) { new ClientValidator().validate(new ClientRecord(inn,"Name",email),2); }
    private static ImportResult load(String... rows) throws IOException {
        Path file = Files.createTempFile("pr11", ".csv");
        try {
            Files.writeString(file, "inn;name;email\n" + String.join("\n", rows) + "\n", StandardCharsets.UTF_8);
            return new ClientImporter().importFromFile(file);
        } finally { Files.deleteIfExists(file); }
    }
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--interactive")) { interactive(); return; }
        units();
        data();
        System.out.println("TOTAL PASS=" + passed + " FAIL=" + failed);
        if (failed > 0) System.exit(1);
    }
    private static void units() {
        // parser valid
        check("unit/1 parser valid", () -> { expect(new ClientParser().parse("1234567890;Иван;ivan@mail.ru", 2).inn().equals("1234567890")); });
        // parser field count
        check("unit/2 parser field count", () -> { error(IllegalArgumentException.class, () -> new ClientParser().parse("123;Name", 2)); });
        // parser blank
        check("unit/3 parser blank", () -> { expect(new ClientParser().parse("", 3) == null); });
        // validator 10 digits
        check("unit/4 validator 10 digits", () -> { valid("1234567890", "a@b"); });
        // validator 12 digits
        check("unit/5 validator 12 digits", () -> { valid("123456789012", "a@b"); });
        // validator 11 digits
        check("unit/6 validator 11 digits", () -> { error(IllegalArgumentException.class, () -> valid("12345678901", "a@b")); });
        // validator letters
        check("unit/7 validator letters", () -> { error(IllegalArgumentException.class, () -> valid("abcdefghij", "a@b")); });
        // validator email
        check("unit/8 validator email", () -> { valid("1234567890", "ivan@mail.ru"); });
        // validator missing at
        check("unit/9 validator missing at", () -> { error(IllegalArgumentException.class, () -> valid("1234567890", "bad")); });
        // validator empty left
        check("unit/10 validator empty left", () -> { error(IllegalArgumentException.class, () -> valid("1234567890", "@mail.ru")); });
        // import three records
        check("unit/11 import three records", () -> { ImportResult r = load("1234567890;A;a@b", "123456789012;B;b@c", "2222222222;C;c@d"); expect(r.accepted() == 3 && r.rejected() == 0); });
        // import continues after errors
        check("unit/12 import continues after errors", () -> { ImportResult r = load("bad;A;a@b", "1234567890;B;bad", "2222222222;C;c@d"); expect(r.accepted() == 1 && r.rejected() == 2 && r.errors().get(0).contains("строка 2") && r.errors().get(1).contains("строка 3")); });
        // missing file IOException
        check("unit/13 missing file IOException", () -> { Path d = Files.createTempDirectory("pr11-missing"); try { error(IOException.class, () -> new ClientImporter().importFromFile(d.resolve("absent.csv"))); } finally { Files.delete(d); } });
        // header skipped
        check("unit/14 header skipped", () -> { expect(load("1234567890;A;a@b", "2222222222;B;b@c").accepted() == 2); });
        // duplicate variant behavior
        check("unit/15 duplicate variant behavior", () -> { ImportResult r = load("1234567890;A;a@b", "1234567890;B;b@c"); expect(r.accepted() == 1 && r.rejected() == 0 && r.skippedDuplicates().size() == 1); });
        // blank lines ignored
        check("unit/16 blank lines ignored", () -> { ImportResult r = load("", "#comment", "1234567890;A;a@b", ""); expect(r.accepted() == 1 && r.rejected() == 0); });
        // result counts
        check("unit/17 result counts", () -> { ImportResult r = new ImportResult(5, 2, List.of()); expect(r.accepted() == 5 && r.rejected() == 2); });
        // error contains physical line
        check("unit/18 error contains physical line", () -> { expect(load("123;A;a@b").errors().get(0).startsWith("строка 2:")); });
        // variant A duplicate separate
        check("unit/19 variant A duplicate separate", () -> { ImportResult r = load("1234567890;A;a@b", "1234567890;B;b@c"); expect(r.errors().isEmpty() && r.skippedDuplicates().equals(List.of("1234567890"))); });
        // variant A repeated duplicates
        check("unit/20 variant A repeated duplicates", () -> { ImportResult r = load("1234567890;A;a@b", "1234567890;B;b@c", "1234567890;C;c@d", "2222222222;D;d@e"); expect(r.accepted() == 2 && r.skippedDuplicates().size() == 2); });
        // variant B list
        check("unit/21 variant B list", () -> { ImportResult r = load("1234567890;A;a@b", "1234567890;B;b@c"); expect(new ClientImporter().addSkippedDuplicates(r).equals(List.of("1234567890"))); });
        // variant B empty
        check("unit/22 variant B empty", () -> { expect(new ClientImporter().addSkippedDuplicates(load("1234567890;A;a@b")).isEmpty()); });
        // empty trailing email
        check("unit/23 empty trailing email", () -> { error(IllegalArgumentException.class, () -> new ClientValidator().validate(new ClientParser().parse("1234567890;A;", 7), 7)); });
        // spaces forbidden
        check("unit/24 spaces forbidden", () -> { error(IllegalArgumentException.class, () -> new ClientParser().parse("1234567890; A;a@b", 2)); });
        // multiple at and empty right
        check("unit/25 multiple at and empty right", () -> { error(IllegalArgumentException.class, () -> valid("1234567890", "a@@b")); error(IllegalArgumentException.class, () -> valid("1234567890", "a@")); });
        // copy result lists
        check("unit/26 copy result lists", () -> { List<String> input = new ArrayList<>(List.of("1234567890")); ImportResult r = new ImportResult(1, 0, List.of(), input); input.clear(); expect(r.skippedDuplicates().size() == 1); error(UnsupportedOperationException.class, () -> r.skippedDuplicates().clear()); });
        // invalid duplicate is validation error
        check("unit/27 invalid duplicate is validation error", () -> { ImportResult r = load("1234567890;A;a@b", "1234567890;B;bad"); expect(r.rejected() == 1 && r.skippedDuplicates().isEmpty()); });
        // imports independent
        check("unit/28 imports independent", () -> { ClientImporter i = new ClientImporter(); Path f = Files.createTempFile("pr11", ".csv"); try { Files.writeString(f, "inn;name;email\n1234567890;A;a@b\n"); expect(i.importFromFile(f).accepted() == 1 && i.importFromFile(f).accepted() == 1); } finally { Files.delete(f); } });
    }
    private static void data() throws IOException {
        ImportResult r = new ClientImporter().importFromFile(Path.of("data/sample.csv"));
        check("data/accepted", () -> expect(r.accepted() == 4));
        check("data/rejected", () -> expect(r.rejected() == 4));
        check("data/duplicates", () -> expect(r.skippedDuplicates().equals(List.of("1234567890", "123456789012", "2222222222"))));
        check("data/lines", () -> expect(r.errors().stream().map(x -> x.split(":")[0]).toList().equals(List.of("строка 4", "строка 5", "строка 6", "строка 7"))));
        System.out.println("IMPORT accepted=" + r.accepted() + " rejected=" + r.rejected() + " skipped=" + r.skippedDuplicates().size());
    }
    private static void interactive() {
        System.out.println("Введите путь к CSV или exit");
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank() || line.equals("exit")) break;
            try {
                ImportResult r = new ClientImporter().importFromFile(Path.of(line));
                System.out.println("accepted=" + r.accepted() + " rejected=" + r.rejected() + " skipped=" + r.skippedDuplicates().size());
                r.errors().forEach(System.out::println);
                System.out.println("skippedDuplicates=" + r.skippedDuplicates());
            } catch (IOException | IllegalArgumentException e) { System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage()); }
        }
    }
}
