package exam;

import java.util.*;

/** Small CSV reader for the question import. Handles quoted values, commas and line breaks inside quotes. */
final class Csv {
    /** Returns one String[] per record. Empty lines are skipped. */
    static List<String[]> parse(String text) {
        List<String[]> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        boolean quoted = false, any = false;
        if (text.startsWith("﻿")) text = text.substring(1); // Excel adds a byte order mark
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') { cell.append('"'); i++; }
                else if (c == '"') quoted = false;
                else cell.append(c);
            } else if (c == '"') {
                quoted = true; any = true;
            } else if (c == ',') {
                row.add(cell.toString().trim()); cell.setLength(0); any = true;
            } else if (c == '\n' || c == '\r') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') i++;
                if (any || cell.length() > 0) { row.add(cell.toString().trim()); rows.add(row.toArray(new String[0])); }
                row = new ArrayList<>(); cell.setLength(0); any = false;
            } else {
                cell.append(c);
            }
        }
        if (any || cell.length() > 0) { row.add(cell.toString().trim()); rows.add(row.toArray(new String[0])); }
        return rows;
    }
}
