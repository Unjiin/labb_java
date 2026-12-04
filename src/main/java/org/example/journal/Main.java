package org.example.journal;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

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
            } catch (IOException | SQLException e) {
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

    private static void run(Path input, BufferedWriter report) throws IOException, SQLException {
        CsvJournal.Result data = CsvJournal.read(input);
        CsvJournal.writeErrors(input.resolveSibling("errors.txt"), data);
        print(report, "1) Прочитано строк: %d; разобрано: %d; пропущено: %d"
                .formatted(data.total(), data.loans().size(), data.errors().size()));
        for (String error : data.errors()) {
            print(report, "   " + error);
        }

        String url = System.getenv().getOrDefault("LAB_DB_URL", "jdbc:postgresql://localhost:5433/library");
        String user = System.getenv().getOrDefault("LAB_DB_USER", "student");
        String password = System.getenv().getOrDefault("LAB_DB_PASSWORD", "student");
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            LoanDatabase db = new LoanDatabase(connection);
            db.replaceAll(data.loans());
            LoanDatabase.Summary summary = db.summary();
            print(report, "2) Загружено в базу: " + summary.count());
            String range = summary.count() == 0 ? "" : ", с " + summary.first() + " по " + summary.last();
            print(report, "3) Сводка: выдач " + summary.count() + range);
            print(report, "4) Три самых спрашиваемых автора:");
            for (LoanDatabase.AuthorCount author : db.topAuthors()) {
                print(report, "   %s — %d".formatted(author.author(), author.count()));
            }
            print(report, "5) Выдачи дольше 14 дней:");
            for (Loan loan : db.longerThan(14)) {
                print(report, "   %s · %s · %d дн.".formatted(loan.reader(), loan.title(), loan.days()));
            }
            print(report, "6) Средний срок по читателям:");
            for (LoanDatabase.ReaderMean reader : db.meanByReader()) {
                print(report, "   %s: выдач %d, в среднем %d дн.".formatted(reader.reader(), reader.count(), reader.days()));
            }
            LoanDatabase.Extension extension = db.tryExtension("Иванов И.", 7);
            print(report, ("7) Продление и откат: строк затронуто %d; дней было %d, "
                    + "внутри транзакции %d, после отката %d")
                    .formatted(extension.changed(), extension.before(), extension.inside(), extension.after()));
        }
    }

    private static void print(BufferedWriter report, String line) throws IOException {
        report.write(line);
        report.newLine();
        System.out.println(line);
    }
}
