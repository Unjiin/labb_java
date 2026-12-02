package org.example.journal;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Укажите один путь к operations.csv");
            System.exit(1);
        }
        Path input = Path.of(args.length == 0 ? "operations.csv" : args[0]).toAbsolutePath().normalize();
        boolean failed = false;
        try (BufferedWriter report = Files.newBufferedWriter(input.resolveSibling("report.txt"), StandardCharsets.UTF_8)) {
            try {
                run(input, report);
            } catch (IOException e) {
                print(report, "Ошибка: " + e.getMessage());
                failed = true;
            }
        } catch (IOException e) {
            System.err.println("Ошибка записи отчёта: " + e.getMessage());
            failed = true;
        }
        if (failed) {
            System.exit(1);
        }
    }

    private static void run(Path input, BufferedWriter report) throws IOException {
        CsvJournal.Result data = CsvJournal.read(input);
        CsvJournal.writeErrors(input.resolveSibling("errors.txt"), data);
        print(report, "1) Прочитано строк: %d; разобрано: %d; пропущено: %d"
                .formatted(data.total(), data.loans().size(), data.errors().size()));
        for (String error : data.errors()) {
            print(report, "   " + error);
        }
    }

    private static void print(BufferedWriter report, String line) throws IOException {
        report.write(line);
        report.newLine();
        System.out.println(line);
    }
}
