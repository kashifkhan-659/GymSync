package com.gymsync.persistence;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.Temporal;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * addition (§11.1): the SQLite file. Runs schema.sql on open and gives each load/save one connection
 * in one transaction. All SQL lives in this package.
 */
public class Database {

    @FunctionalInterface
    public interface Work {
        void run(Connection connection) throws SQLException;
    }

    @FunctionalInterface
    public interface RowReader {
        void read(ResultSet row) throws SQLException;
    }

    private final String url;

    public Database(String path) {
        File parent = new File(path).getAbsoluteFile().getParentFile();
        parent.mkdirs();
        this.url = "jdbc:sqlite:" + path;
        transaction(c -> {
            try (Statement s = c.createStatement()) {
                for (String sql : readSchema().split(";")) {
                    if (!sql.isBlank()) {
                        s.execute(sql);
                    }
                }
                // addition (§11.9): files made before the inbox "read" flag get the column, existing rows unread
                if (!hasColumn(c, "notifications", "is_read")) {
                    s.execute("ALTER TABLE notifications ADD COLUMN is_read INTEGER NOT NULL DEFAULT 0");
                }
            }
        });
    }

    private static boolean hasColumn(Connection c, String table, String column) throws SQLException {
        boolean[] found = {false};
        forEach(c, "PRAGMA table_info(" + table + ")", rs -> found[0] |= column.equals(rs.getString("name")));
        return found[0];
    }

    /** Runs the work in one transaction; rolls back on any error. */
    public void transaction(Work work) {
        try (Connection c = DriverManager.getConnection(url)) {
            c.setAutoCommit(false);
            try {
                work.run(c);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    private static String readSchema() {
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---- helpers for the stores ----

    public static void forEach(Connection c, String sql, RowReader reader) throws SQLException {
        try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                reader.read(rs);
            }
        }
    }

    /** Inserts one row; values in table column order (dates passed through text()). */
    public static void insert(Connection c, String table, Object... values) throws SQLException {
        String marks = String.join(",", Collections.nCopies(values.length, "?"));
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO " + table + " VALUES (" + marks + ")")) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            ps.executeUpdate();
        }
    }

    /** ISO text for a date, time or date-time; null stays null. */
    public static String text(Temporal value) {
        return value == null ? null : value.toString();
    }

    public static void clear(Connection c, String... tables) throws SQLException {
        try (Statement s = c.createStatement()) {
            for (String table : tables) {
                s.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    public static LocalDate date(ResultSet rs, String column) throws SQLException {
        String text = rs.getString(column);
        return text == null ? null : LocalDate.parse(text);
    }

    public static LocalDateTime dateTime(ResultSet rs, String column) throws SQLException {
        String text = rs.getString(column);
        return text == null ? null : LocalDateTime.parse(text);
    }

    public static LocalTime time(ResultSet rs, String column) throws SQLException {
        String text = rs.getString(column);
        return text == null ? null : LocalTime.parse(text);
    }
}
