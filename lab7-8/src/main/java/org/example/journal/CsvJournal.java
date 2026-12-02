package org.example.journal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

class CsvJournal {
    record Result(List<Loan> loans, List<String> errors) {
        Result {
            loans = List.copyOf(loans);
            errors = List.copyOf(errors);
        }

        int total() {
            return loans.size() + errors.size();
        }
    }

    static Result read(Path file) throws IOException {
        List<Loan> loans = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            if (reader.readLine() == null) {
                throw new IOException("В журнале отсутствует заголовок");
            }
            String line;
            for (int number = 2; (line = reader.readLine()) != null; number++) {
                try {
                    loans.add(parse(line));
                } catch (IllegalArgumentException e) {
                    errors.add("строка " + number + ": " + e.getMessage());
                }
            }
        }
        return new Result(loans, errors);
    }

    private static Loan parse(String line) {
        if (line.isBlank()) {
            throw new IllegalArgumentException("пустая строка");
        }
        String[] fields = line.split(";", -1);
        if (fields.length != 5) {
            throw new IllegalArgumentException("полей " + fields.length + ", а нужно 5");
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].strip();
        }
        LocalDate date = parseDate(fields[0]);
        if (fields[1].isEmpty() || fields[2].isEmpty() || fields[3].isEmpty()) {
            throw new IllegalArgumentException("не заполнен читатель, автор или название");
        }
        int days;
        try {
            days = Integer.parseInt(fields[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("срок «" + fields[4] + "» не число", e);
        }
        if (days <= 0) {
            throw new IllegalArgumentException("срок должен быть положительным");
        }
        return new Loan(date, fields[1], fields[2], fields[3], days);
    }

    private static LocalDate parseDate(String text) {
        String error = "дата «" + text + "» не в формате ГГГГ-ММ-ДД";
        if (text.length() != 10) {
            throw new IllegalArgumentException(error);
        }
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(error, e);
        }
    }

    static void writeErrors(Path file, Result result) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("Разобрано строк: " + result.loans().size() + " из " + result.total());
            writer.newLine();
            for (String error : result.errors()) {
                writer.write(error);
                writer.newLine();
            }
        }
    }
}
