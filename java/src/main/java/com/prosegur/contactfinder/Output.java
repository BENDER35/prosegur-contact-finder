package com.prosegur.contactfinder;

import com.prosegur.contactfinder.Models.CheckResult;
import com.prosegur.contactfinder.Models.Dataset;
import com.prosegur.contactfinder.Models.Hit;
import com.prosegur.contactfinder.Models.Source;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Console, CSV and JSON rendering. */
public final class Output {
    public static final String VERSION = "1.0.0";

    private Output() {
    }

    public static void printHelp(I18n i18n) {
        System.out.println(i18n.t("app.title") + " " + VERSION);
        System.out.println(i18n.t("app.subtitle"));
        System.out.println();
        System.out.println(i18n.t("help.usage"));
        System.out.println();
        System.out.println(i18n.t("help.commands"));
        System.out.println("  " + i18n.t("cmd.search"));
        System.out.println("  " + i18n.t("cmd.list"));
        System.out.println("  " + i18n.t("cmd.contacts"));
        System.out.println("  " + i18n.t("cmd.people"));
        System.out.println("  " + i18n.t("cmd.sources"));
        System.out.println("  " + i18n.t("cmd.check"));
        System.out.println("  " + i18n.t("cmd.stats"));
        System.out.println("  " + i18n.t("cmd.version"));
        System.out.println("  " + i18n.t("cmd.help"));
        System.out.println();
        System.out.println(i18n.t("help.options"));
        System.out.println("  " + i18n.t("opt.country"));
        System.out.println("  " + i18n.t("opt.category"));
        System.out.println("  " + i18n.t("opt.area"));
        System.out.println("  " + i18n.t("opt.type"));
        System.out.println("  " + i18n.t("opt.limit"));
        System.out.println("  " + i18n.t("opt.format"));
        System.out.println("  " + i18n.t("opt.lang"));
        System.out.println("  " + i18n.t("opt.data"));
        System.out.println("  " + i18n.t("opt.timeout"));
        System.out.println("  " + i18n.t("opt.help"));
        System.out.println("  " + i18n.t("opt.version"));
        System.out.println();
        System.out.println(i18n.t("help.examples"));
        for (int i = 1; i <= 6; i++) {
            System.out.println("  prosegur-contact-finder " + i18n.t("example." + i));
        }
        System.out.println();
        System.out.println(i18n.t("help.footer"));
    }

    public static void printVersion(I18n i18n) {
        System.out.println(i18n.t("app.title") + " " + VERSION);
    }

    public static void printHits(List<Hit> hits, String query, int total, int limit,
                                 String format, I18n i18n, String origin) {
        switch (format) {
            case "json" -> printHitsJson(hits, query, total, origin);
            case "csv" -> printHitsCsv(hits);
            default -> printHitsTable(hits, query, total, limit, i18n, origin);
        }
    }

    private static void printHitsTable(List<Hit> hits, String query, int total, int limit,
                                       I18n i18n, String origin) {
        System.out.println(i18n.t("msg.data", formatOrigin(origin, i18n)));
        if (!query.isBlank()) System.out.println(i18n.t("msg.query", query));
        System.out.println(i18n.t("msg.results", total));
        if (total > hits.size() && limit > 0) {
            System.out.println(i18n.t("msg.limit", hits.size(), total));
        }
        if (hits.isEmpty()) {
            System.out.println(i18n.t("msg.no_results"));
            return;
        }
        System.out.println();

        String[] headers = {
                i18n.t("label.type"), i18n.t("label.name"), i18n.t("label.role"),
                i18n.t("label.org"), i18n.t("label.country"), i18n.t("label.phone"),
                i18n.t("label.email"), i18n.t("label.address"), i18n.t("label.source")
        };
        int[] max = {9, 32, 30, 24, 12, 22, 30, 40, 34};
        List<String[]> rows = new ArrayList<>();
        for (Hit hit : hits) {
            rows.add(new String[]{
                    hit.type().equals("contact") ? i18n.t("type.contact") : i18n.t("type.person"),
                    hit.name(), hit.role(), hit.organization(),
                    hit.country().isBlank() ? hit.countryCode() : hit.country(),
                    hit.phone(), hit.email(),
                    hit.address().isBlank() ? hit.city() : hit.address(),
                    hit.sourceUrl()
            });
        }
        printTable(headers, rows, max);
    }

    private static void printHitsCsv(List<Hit> hits) {
        System.out.println("type,id,name,role,organization,country_code,country,category,phone,email,address,city,website,source_url,notes,bio");
        for (Hit hit : hits) {
            System.out.println(String.join(",",
                    Csv.quote(hit.type()), Csv.quote(hit.id()), Csv.quote(hit.name()),
                    Csv.quote(hit.role()), Csv.quote(hit.organization()),
                    Csv.quote(hit.countryCode()), Csv.quote(hit.country()),
                    Csv.quote(hit.category()), Csv.quote(hit.phone()), Csv.quote(hit.email()),
                    Csv.quote(hit.address()), Csv.quote(hit.city()), Csv.quote(hit.website()),
                    Csv.quote(hit.sourceUrl()), Csv.quote(hit.notes()), Csv.quote(hit.bio())));
        }
    }

    private static void printHitsJson(List<Hit> hits, String query, int total, String origin) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"query\": ").append(jsonString(query)).append(",\n");
        sb.append("  \"count\": ").append(total).append(",\n");
        sb.append("  \"data_origin\": ").append(jsonString(origin)).append(",\n");
        sb.append("  \"results\": [\n");
        for (int i = 0; i < hits.size(); i++) {
            Hit hit = hits.get(i);
            Map<String, String> obj = new LinkedHashMap<>();
            obj.put("type", hit.type());
            obj.put("id", hit.id());
            obj.put("name", hit.name());
            obj.put("role", hit.role());
            obj.put("organization", hit.organization());
            obj.put("country_code", hit.countryCode());
            obj.put("country", hit.country());
            obj.put("category", hit.category());
            obj.put("phone", hit.phone());
            obj.put("email", hit.email());
            obj.put("address", hit.address());
            obj.put("city", hit.city());
            obj.put("website", hit.website());
            obj.put("source_url", hit.sourceUrl());
            obj.put("notes", hit.notes());
            obj.put("bio", hit.bio());
            appendJsonObject(sb, obj, "    ");
            if (i + 1 < hits.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append("  ]\n");
        sb.append("}\n");
        System.out.print(sb);
    }

    public static void printSources(List<Source> sources, String format, I18n i18n) {
        if (format.equals("json")) {
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < sources.size(); i++) {
                Source s = sources.get(i);
                Map<String, String> obj = new LinkedHashMap<>();
                obj.put("id", s.id());
                obj.put("title", s.title());
                obj.put("url", s.url());
                obj.put("type", s.type());
                obj.put("last_checked", s.lastChecked());
                obj.put("notes", s.notes());
                appendJsonObject(sb, obj, "  ");
                if (i + 1 < sources.size()) sb.append(",");
                sb.append("\n");
            }
            sb.append("]\n");
            System.out.print(sb);
            return;
        }
        if (format.equals("csv")) {
            System.out.println("id,title,url,type,last_checked,notes");
            for (Source s : sources) {
                System.out.println(String.join(",",
                        Csv.quote(s.id()), Csv.quote(s.title()), Csv.quote(s.url()),
                        Csv.quote(s.type()), Csv.quote(s.lastChecked()), Csv.quote(s.notes())));
            }
            return;
        }
        String[] headers = {i18n.t("label.title"), i18n.t("label.url"), i18n.t("label.type"), i18n.t("label.date")};
        List<String[]> rows = new ArrayList<>();
        for (Source s : sources) {
            rows.add(new String[]{s.title(), s.url(), s.type(), s.lastChecked()});
        }
        printTable(headers, rows, new int[]{44, 62, 12, 12});
    }

    public static void printStats(Dataset ds, String format, I18n i18n) {
        Map<String, Integer> countries = DataStore.counts(ds.contacts().stream()
                .map(c -> c.country().isBlank() ? c.countryCode() : c.country()).toList());
        Map<String, Integer> categories = DataStore.counts(ds.contacts().stream()
                .map(c -> c.category()).toList());
        Map<String, Integer> areas = DataStore.counts(ds.people().stream()
                .map(p -> p.area()).toList());

        if (format.equals("json")) {
            StringBuilder sb = new StringBuilder("{\n");
            sb.append("  \"contacts\": ").append(ds.contacts().size()).append(",\n");
            sb.append("  \"people\": ").append(ds.people().size()).append(",\n");
            sb.append("  \"sources\": ").append(ds.sources().size()).append(",\n");
            sb.append("  \"countries\": ");
            appendJsonCountMap(sb, countries, "  ");
            sb.append(",\n  \"categories\": ");
            appendJsonCountMap(sb, categories, "  ");
            sb.append(",\n  \"areas\": ");
            appendJsonCountMap(sb, areas, "  ");
            sb.append("\n}\n");
            System.out.print(sb);
            return;
        }
        if (format.equals("csv")) {
            System.out.println("metric,key,value");
            System.out.println("contacts,," + ds.contacts().size());
            System.out.println("people,," + ds.people().size());
            System.out.println("sources,," + ds.sources().size());
            for (Map.Entry<String, Integer> e : countries.entrySet()) {
                System.out.println("country," + Csv.quote(e.getKey()) + "," + e.getValue());
            }
            for (Map.Entry<String, Integer> e : categories.entrySet()) {
                System.out.println("category," + Csv.quote(e.getKey()) + "," + e.getValue());
            }
            for (Map.Entry<String, Integer> e : areas.entrySet()) {
                System.out.println("area," + Csv.quote(e.getKey()) + "," + e.getValue());
            }
            return;
        }

        System.out.println(i18n.t("stats.title"));
        System.out.println(i18n.t("stats.contacts") + ": " + ds.contacts().size());
        System.out.println(i18n.t("stats.people") + ": " + ds.people().size());
        System.out.println(i18n.t("stats.sources") + ": " + ds.sources().size());
        System.out.println(i18n.t("stats.countries") + ": " + countries.size());
        System.out.println();
        printCountMap(i18n.t("stats.by_country"), countries);
        printCountMap(i18n.t("stats.by_category"), categories);
        printCountMap(i18n.t("stats.by_area"), areas);
    }

    public static void printCheckResults(List<CheckResult> results, I18n i18n) {
        int ok = 0;
        for (CheckResult r : results) {
            if (r.ok()) {
                ok++;
                System.out.println("[" + i18n.t("msg.ok", r.status()) + "] " + r.title() + " - " + r.url());
            } else {
                String reason = r.error() == null || r.error().isBlank()
                        ? String.valueOf(r.status()) : r.error();
                System.out.println("[" + i18n.t("msg.fail", reason) + "] " + r.title() + " - " + r.url());
            }
        }
        System.out.println();
        System.out.println(i18n.t("msg.summary", ok, results.size() - ok));
    }

    private static String formatOrigin(String origin, I18n i18n) {
        if (origin == null || origin.isBlank()) return i18n.t("msg.embedded");
        if (origin.equals("embedded")) return i18n.t("msg.embedded");
        if (origin.startsWith("external: ")) return i18n.t("msg.external", origin.substring("external: ".length()));
        return origin;
    }

    private static void printTable(String[] headers, List<String[]> rows, int[] max) {
        int n = headers.length;
        int[] widths = new int[n];
        for (int i = 0; i < n; i++) {
            widths[i] = Math.min(max[i], Math.max(3, headers[i].length()));
            for (String[] row : rows) {
                widths[i] = Math.max(widths[i], Math.min(max[i], safe(row[i]).length()));
            }
        }
        StringBuilder header = new StringBuilder();
        StringBuilder sep = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) {
                header.append(" | ");
                sep.append("-+-");
            }
            header.append(pad(headers[i], widths[i]));
            sep.append("-".repeat(widths[i]));
        }
        System.out.println(header);
        System.out.println(sep);
        for (String[] row : rows) {
            StringBuilder line = new StringBuilder();
            for (int i = 0; i < n; i++) {
                if (i > 0) line.append(" | ");
                line.append(pad(truncate(safe(row[i]), widths[i]), widths[i]));
            }
            System.out.println(line);
        }
    }

    private static void printCountMap(String title, Map<String, Integer> counts) {
        System.out.println(title + ":");
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            System.out.println("  " + e.getKey() + ": " + e.getValue());
        }
        System.out.println();
    }

    private static void appendJsonCountMap(StringBuilder sb, Map<String, Integer> map, String indent) {
        sb.append("{\n");
        int i = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            sb.append(indent).append("  ").append(jsonString(e.getKey())).append(": ").append(e.getValue());
            if (++i < map.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append(indent).append("}");
    }

    private static void appendJsonObject(StringBuilder sb, Map<String, String> obj, String indent) {
        sb.append(indent).append("{\n");
        int i = 0;
        for (Map.Entry<String, String> e : obj.entrySet()) {
            sb.append(indent).append("  ").append(jsonString(e.getKey())).append(": ")
                    .append(jsonString(e.getValue()));
            if (++i < obj.size()) sb.append(",");
            sb.append("\n");
        }
        sb.append(indent).append("}");
    }

    private static String jsonString(String value) {
        if (value == null) value = "";
        StringBuilder sb = new StringBuilder(value.length() + 2);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String pad(String value, int width) {
        String s = truncate(value, width);
        if (s.length() >= width) return s;
        return s + " ".repeat(width - s.length());
    }

    private static String truncate(String value, int width) {
        String s = safe(value);
        if (s.length() <= width) return s;
        if (width <= 1) return s.substring(0, width);
        return s.substring(0, width - 1) + "…";
    }

    private static String safe(String value) {
        return value == null ? "" : value.replace('\n', ' ').replace('\r', ' ');
    }
}
