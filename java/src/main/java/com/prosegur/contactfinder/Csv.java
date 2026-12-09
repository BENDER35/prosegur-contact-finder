package com.prosegur.contactfinder;

import java.util.ArrayList;
import java.util.List;

/** Minimal RFC 4180 CSV reader/writer. No external dependencies. */
public final class Csv {
    private Csv() {
    }

    public static List<List<String>> parse(String text) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        int i = 0;
        int n = text.length();
        if (n > 0 && text.charAt(0) == '\uFEFF') i = 1;

        while (i < n) {
            char ch = text.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < n && text.charAt(i + 1) == '"') {
                        field.append('"');
                        i += 2;
                    } else {
                        inQuotes = false;
                        i++;
                    }
                } else {
                    field.append(ch);
                    i++;
                }
                continue;
            }
            if (ch == '"') {
                inQuotes = true;
                i++;
            } else if (ch == ',') {
                row.add(field.toString());
                field.setLength(0);
                i++;
            } else if (ch == '\r') {
                i++;
            } else if (ch == '\n') {
                row.add(field.toString());
                field.setLength(0);
                if (!isBlank(row)) rows.add(row);
                row = new ArrayList<>();
                i++;
            } else {
                field.append(ch);
                i++;
            }
        }
        if (field.length() > 0 || !row.isEmpty()) {
            row.add(field.toString());
            if (!isBlank(row)) rows.add(row);
        }
        return rows;
    }

    private static boolean isBlank(List<String> row) {
        for (String value : row) {
            if (value != null && !value.isEmpty()) return false;
        }
        return true;
    }

    public static String quote(String value) {
        if (value == null) value = "";
        boolean needsQuote = value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
        if (!needsQuote) return value;
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
