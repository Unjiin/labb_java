package org.example.journal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

class LoanDatabase {
    record Summary(long count, LocalDate first, LocalDate last) {}
    record AuthorCount(String author, long count) {}
    record ReaderMean(String reader, long count, int days) {}
    record Extension(int changed, long before, long inside, long after) {}

    private final Connection connection;

    LoanDatabase(Connection connection) {
        this.connection = connection;
    }

    void replaceAll(List<Loan> loans) throws SQLException {
        connection.setAutoCommit(false);
        try {
            try (Statement schema = connection.createStatement()) {
                schema.executeUpdate("DROP TABLE IF EXISTS library_loans");
                schema.executeUpdate("""
                        CREATE TABLE library_loans (
                            id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            loan_date DATE NOT NULL,
                            reader_name TEXT NOT NULL,
                            author TEXT NOT NULL,
                            title TEXT NOT NULL,
                            days INTEGER NOT NULL CHECK (days > 0)
                        )
                        """);
            }
            String sql = "INSERT INTO library_loans (loan_date, reader_name, author, title, days) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement insert = connection.prepareStatement(sql)) {
                for (Loan loan : loans) {
                    insert.setObject(1, loan.date());
                    insert.setString(2, loan.reader());
                    insert.setString(3, loan.author());
                    insert.setString(4, loan.title());
                    insert.setInt(5, loan.days());
                    insert.addBatch();
                }
                insert.executeBatch();
            }
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        }
        connection.setAutoCommit(true);
    }

    Summary summary() throws SQLException {
        String sql = "SELECT COUNT(*) AS total, MIN(loan_date) AS first_day, MAX(loan_date) AS last_day FROM library_loans";
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            rs.next();
            return new Summary(rs.getLong("total"), rs.getObject("first_day", LocalDate.class),
                    rs.getObject("last_day", LocalDate.class));
        }
    }

    List<AuthorCount> topAuthors() throws SQLException {
        String sql = """
                SELECT author, COUNT(*) AS total FROM library_loans
                GROUP BY author ORDER BY total DESC, author COLLATE "C" LIMIT 3
                """;
        List<AuthorCount> authors = new ArrayList<>();
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                authors.add(new AuthorCount(rs.getString("author"), rs.getLong("total")));
            }
        }
        return authors;
    }

    List<Loan> longerThan(int days) throws SQLException {
        String sql = """
                SELECT loan_date, reader_name, author, title, days FROM library_loans
                WHERE days > ? ORDER BY days DESC, reader_name COLLATE "C", loan_date, id
                """;
        List<Loan> loans = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, days);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(new Loan(rs.getObject("loan_date", LocalDate.class), rs.getString("reader_name"),
                            rs.getString("author"), rs.getString("title"), rs.getInt("days")));
                }
            }
        }
        return loans;
    }

    List<ReaderMean> meanByReader() throws SQLException {
        String sql = """
                SELECT reader_name, COUNT(*) AS total, ROUND(AVG(days)) AS mean_days FROM library_loans
                GROUP BY reader_name ORDER BY reader_name COLLATE "C"
                """;
        List<ReaderMean> means = new ArrayList<>();
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                means.add(new ReaderMean(rs.getString("reader_name"), rs.getLong("total"), rs.getInt("mean_days")));
            }
        }
        return means;
    }

    Extension tryExtension(String reader, int extraDays) throws SQLException {
        connection.setAutoCommit(false);
        long before;
        long inside;
        int changed;
        try {
            before = totalDays(reader);
            try (PreparedStatement update = connection.prepareStatement(
                    "UPDATE library_loans SET days = days + ? WHERE reader_name = ?")) {
                update.setInt(1, extraDays);
                update.setString(2, reader);
                changed = update.executeUpdate();
            }
            inside = totalDays(reader);
        } finally {
            connection.rollback();
            connection.setAutoCommit(true);
        }
        return new Extension(changed, before, inside, totalDays(reader));
    }

    private long totalDays(String reader) throws SQLException {
        String sql = "SELECT COALESCE(SUM(days), 0) FROM library_loans WHERE reader_name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, reader);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }
}
