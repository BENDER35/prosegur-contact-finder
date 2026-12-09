package com.prosegur.contactfinder;

import com.prosegur.contactfinder.Models.Contact;
import com.prosegur.contactfinder.Models.Dataset;
import com.prosegur.contactfinder.Models.Hit;
import com.prosegur.contactfinder.Models.Person;
import com.prosegur.contactfinder.Models.Source;

import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Loads and searches the bundled public data set. */
public final class DataStore {
    private final List<Contact> contacts;
    private final List<Person> people;
    private final List<Source> sources;
    private final String origin;

    private DataStore(List<Contact> contacts, List<Person> people, List<Source> sources, String origin) {
        this.contacts = contacts;
        this.people = people;
        this.sources = sources;
        this.origin = origin;
    }

    public static DataStore load(String explicitDataDir) throws IOException {
        Path external = resolveDataDir(explicitDataDir);
        List<String> origins = new ArrayList<>();

        List<Contact> contacts = new ArrayList<>();
        List<List<String>> contactRows = readTable("contacts.csv", external, origins);
        if (!contactRows.isEmpty()) {
            Map<String, Integer> h = header(contactRows.get(0));
            for (int i = 1; i < contactRows.size(); i++) {
                List<String> r = contactRows.get(i);
                contacts.add(new Contact(
                        get(r, h, "id"), get(r, h, "country_code"), get(r, h, "country"),
                        get(r, h, "organization"), get(r, h, "category"), get(r, h, "name"),
                        get(r, h, "service"), get(r, h, "phone"), get(r, h, "email"),
                        get(r, h, "address"), get(r, h, "city"), get(r, h, "website"),
                        get(r, h, "source_url"), get(r, h, "notes")));
            }
        }

        List<Person> people = new ArrayList<>();
        List<List<String>> peopleRows = readTable("people.csv", external, origins);
        if (!peopleRows.isEmpty()) {
            Map<String, Integer> h = header(peopleRows.get(0));
            for (int i = 1; i < peopleRows.size(); i++) {
                List<String> r = peopleRows.get(i);
                people.add(new Person(
                        get(r, h, "id"), get(r, h, "name"), get(r, h, "role"),
                        get(r, h, "organization"), get(r, h, "country_code"), get(r, h, "country"),
                        get(r, h, "area"), get(r, h, "email"), get(r, h, "phone"),
                        get(r, h, "address"), get(r, h, "website"), get(r, h, "source_url"),
                        get(r, h, "bio"), get(r, h, "notes")));
            }
        }

        List<Source> sources = new ArrayList<>();
        List<List<String>> sourceRows = readTable("sources.csv", external, origins);
        if (!sourceRows.isEmpty()) {
            Map<String, Integer> h = header(sourceRows.get(0));
            for (int i = 1; i < sourceRows.size(); i++) {
                List<String> r = sourceRows.get(i);
                sources.add(new Source(
                        get(r, h, "id"), get(r, h, "title"), get(r, h, "url"),
                        get(r, h, "type"), get(r, h, "last_checked"), get(r, h, "notes")));
            }
        }

        String origin;
        boolean allExternal = origins.stream().allMatch("external"::equals);
        boolean allEmbedded = origins.stream().allMatch("embedded"::equals);
        if (allExternal) {
            origin = "external: " + external;
        } else if (allEmbedded) {
            origin = "embedded";
        } else {
            origin = "mixed";
        }
        return new DataStore(contacts, people, sources, origin);
    }

    public Dataset dataset() {
        return new Dataset(contacts, people, sources, origin);
    }

    public List<Contact> contacts() {
        return contacts;
    }

    public List<Person> people() {
        return people;
    }

    public List<Source> sources() {
        return sources;
    }

    public String origin() {
        return origin;
    }

    public List<Hit> allHits() {
        List<Hit> hits = new ArrayList<>();
        for (Contact c : contacts) {
            hits.add(new Hit("contact", c.id(), c.name(), c.service(), c.organization(),
                    c.countryCode(), c.country(), c.category(), c.phone(), c.email(),
                    c.address(), c.city(), c.website(), c.sourceUrl(), c.notes(), ""));
        }
        for (Person p : people) {
            hits.add(new Hit("person", p.id(), p.name(), p.role(), p.organization(),
                    p.countryCode(), p.country(), p.area(), p.phone(), p.email(),
                    p.address(), "", p.website(), p.sourceUrl(), p.notes(), p.bio()));
        }
        return hits;
    }

    public List<Hit> search(String query, String country, String category, String area,
                            String type, int limit) {
        String normalizedType = type == null ? "all" : type.toLowerCase(Locale.ROOT);
        List<String> terms = splitTerms(query);
        List<Hit> result = new ArrayList<>();
        for (Hit hit : allHits()) {
            if (normalizedType.equals("contacts") && !hit.type().equals("contact")) continue;
            if (normalizedType.equals("people") && !hit.type().equals("person")) continue;
            if (!matchesCountry(hit, country)) continue;
            if (hit.type().equals("contact") && !matchesValue(hit.category(), category)) continue;
            if (hit.type().equals("person") && !matchesValue(hit.category(), area)) continue;
            if (!matchesTerms(hit, terms)) continue;
            result.add(hit);
        }
        result.sort(Comparator
                .comparingInt((Hit h) -> h.type().equals("contact") ? 0 : 1)
                .thenComparing(h -> normalize(h.name()))
                .thenComparing(h -> normalize(h.organization())));
        if (limit > 0 && result.size() > limit) {
            return new ArrayList<>(result.subList(0, limit));
        }
        return result;
    }

    public int totalMatches(String query, String country, String category, String area, String type) {
        return search(query, country, category, area, type, 0).size();
    }

    private static boolean matchesCountry(Hit hit, String country) {
        if (country == null || country.isBlank()) return true;
        String f = normalize(country);
        String code = normalize(hit.countryCode());
        String name = normalize(hit.country());
        // Los códigos cortos (ES, US, UK...) deben coincidir exactamente para
        // evitar que "ES" case con "Estados Unidos" por subcadena.
        return f.equals(code) || f.equals(name) || (f.length() >= 3 && name.contains(f))
                || (hit.type().equals("person") && f.equals("global") && code.equals("global"));
    }

    private static boolean matchesValue(String value, String filter) {
        if (filter == null || filter.isBlank()) return true;
        String v = normalize(value);
        String f = normalize(filter);
        return v.equals(f) || v.contains(f);
    }

    private static boolean matchesTerms(Hit hit, List<String> terms) {
        if (terms.isEmpty()) return true;
        String haystack = normalize(String.join(" ",
                hit.id(), hit.name(), hit.role(), hit.organization(), hit.countryCode(),
                hit.country(), hit.category(), hit.phone(), hit.email(), hit.address(),
                hit.city(), hit.website(), hit.sourceUrl(), hit.notes(), hit.bio()));
        for (String term : terms) {
            if (!haystack.contains(normalize(term))) return false;
        }
        return true;
    }

    public static List<String> splitTerms(String query) {
        List<String> terms = new ArrayList<>();
        if (query == null) return terms;
        for (String part : query.trim().split("\\s+")) {
            if (!part.isBlank()) terms.add(part);
        }
        return terms;
    }

    public static String normalize(String value) {
        if (value == null) return "";
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            if (Character.getType(c) != Character.NON_SPACING_MARK) {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    public static Map<String, Integer> counts(List<String> values) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String value : values) {
            String key = (value == null || value.isBlank()) ? "(sin dato)" : value;
            counts.merge(key, 1, Integer::sum);
        }
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
        entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey(String.CASE_INSENSITIVE_ORDER)));
        Map<String, Integer> sorted = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : entries) sorted.put(e.getKey(), e.getValue());
        return sorted;
    }

    private static List<List<String>> readTable(String name, Path external, List<String> origins)
            throws IOException {
        if (external != null) {
            Path file = external.resolve(name);
            if (Files.isRegularFile(file)) {
                origins.add("external");
                return Csv.parse(Files.readString(file, StandardCharsets.UTF_8));
            }
        }
        origins.add("embedded");
        try (InputStream in = DataStore.class.getResourceAsStream("/data/" + name)) {
            if (in == null) throw new IOException("Recurso no encontrado: data/" + name);
            return Csv.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static Map<String, Integer> header(List<String> row) {
        Map<String, Integer> h = new LinkedHashMap<>();
        for (int i = 0; i < row.size(); i++) {
            h.put(row.get(i).trim().toLowerCase(Locale.ROOT), i);
        }
        return h;
    }

    private static String get(List<String> row, Map<String, Integer> header, String key) {
        Integer index = header.get(key);
        if (index == null || index < 0 || index >= row.size()) return "";
        String value = row.get(index);
        return value == null ? "" : value.trim();
    }

    private static Path resolveDataDir(String explicit) throws IOException {
        if (explicit != null && !explicit.isBlank()) {
            Path p = Paths.get(explicit).toAbsolutePath().normalize();
            if (Files.isRegularFile(p.resolve("contacts.csv"))) return p;
            throw new IOException("Directorio de datos no válido: " + p);
        }
        String env = System.getenv("PROSEGUR_DATA");
        if (env != null && !env.isBlank()) {
            Path p = Paths.get(env).toAbsolutePath().normalize();
            if (Files.isRegularFile(p.resolve("contacts.csv"))) return p;
        }

        Set<Path> candidates = new LinkedHashSet<>();
        Path cwd = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
        candidates.add(cwd.resolve("data"));
        candidates.add(cwd);
        try {
            Path location = Paths.get(DataStore.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).toAbsolutePath().normalize();
            if (Files.isRegularFile(location)) location = location.getParent();
            for (int i = 0; i < 5 && location != null; i++) {
                candidates.add(location.resolve("data"));
                candidates.add(location);
                location = location.getParent();
            }
        } catch (URISyntaxException | RuntimeException ignored) {
            // Embedded data is still available.
        }
        for (Path candidate : candidates) {
            if (candidate != null && Files.isRegularFile(candidate.resolve("contacts.csv"))) {
                return candidate;
            }
        }
        return null;
    }
}
