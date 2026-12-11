package com.dsa2.sorting.data;

import com.dsa2.sorting.model.SortableRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes {@link SortableRecord} datasets as UTF-8 TSV files
 * ({@code id \t key \t payload}) with strict schema validation.
 */
public final class DatasetIO {
    private static final String HEADER = "id\tkey\tpayload";

    private DatasetIO() {
    }

    public static void writeTsv(Path path, SortableRecord[] records) throws IOException {
        if (records == null) {
            throw new IllegalArgumentException("Records must not be null");
        }
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (SortableRecord record : records) {
                if (record == null) {
                    throw new IllegalArgumentException("Cannot serialize null record");
                }
                writer.write(record.getId() + "\t" + escape(record.getKey()) + "\t" + escape(record.getPayload()));
                writer.newLine();
            }
        }
    }

    public static SortableRecord[] readTsv(Path path) throws IOException {
        List<SortableRecord> records = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null) {
                throw new IllegalArgumentException("Empty dataset file: " + path);
            }
            if (!HEADER.equals(header.trim())) {
                throw new IllegalArgumentException("Invalid TSV header, expected '" + HEADER + "' but got '" + header + "'");
            }
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\t", -1);
                if (parts.length != 3) {
                    throw new IllegalArgumentException(
                            "Malformed record at line " + lineNumber + ": expected 3 tab-separated columns, got " + parts.length);
                }
                long id;
                try {
                    id = Long.parseLong(parts[0]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid numeric id at line " + lineNumber + ": " + parts[0], e);
                }
                records.add(new SortableRecord(id, unescape(parts[1]), unescape(parts[2])));
            }
        }
        return records.toArray(new SortableRecord[0]);
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescape(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                char next = value.charAt(++i);
                switch (next) {
                    case 't' -> sb.append('\t');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case '\\' -> sb.append('\\');
                    default -> {
                        sb.append('\\');
                        sb.append(next);
                    }
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
