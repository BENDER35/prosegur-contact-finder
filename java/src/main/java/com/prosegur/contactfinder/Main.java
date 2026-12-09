package com.prosegur.contactfinder;

import com.prosegur.contactfinder.Models.CheckResult;
import com.prosegur.contactfinder.Models.Hit;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Command-line entry point. */
public final class Main {
    private static final Set<String> COMMANDS = Set.of(
            "search", "list", "contacts", "people", "sources", "check-sources",
            "stats", "version", "help");

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        int code = run(args);
        if (code != 0) System.exit(code);
    }

    static int run(String[] args) {
        String lang = preScanLang(args);
        I18n i18n = new I18n(lang);
        if (!I18n.isValid(lang)) {
            System.err.println(i18n.t("err.invalid_lang", lang));
            return 1;
        }

        Options options;
        try {
            options = parse(args, i18n);
        } catch (UsageException e) {
            System.err.println(i18n.t(e.key, e.args));
            System.err.println(i18n.t("err.hint"));
            return 1;
        }

        if (options.help) {
            Output.printHelp(i18n);
            return 0;
        }
        if (options.version || options.command.equals("version")) {
            Output.printVersion(i18n);
            return 0;
        }
        if (options.command.equals("help")) {
            Output.printHelp(i18n);
            return 0;
        }

        DataStore store;
        try {
            store = DataStore.load(options.data);
        } catch (Exception e) {
            System.err.println(i18n.t("err.data_not_found", e.getMessage()));
            System.err.println(i18n.t("msg.data_hint"));
            return 2;
        }

        try {
            switch (options.command) {
                case "sources" -> Output.printSources(store.sources(), options.format, i18n);
                case "stats" -> Output.printStats(store.dataset(), options.format, i18n);
                case "check-sources" -> {
                    List<CheckResult> results = SourceChecker.check(store.sources(), options.timeout);
                    Output.printCheckResults(results, i18n);
                }
                default -> {
                    String type = switch (options.command) {
                        case "contacts" -> "contacts";
                        case "people" -> "people";
                        default -> options.type;
                    };
                    String query = String.join(" ", options.terms).trim();
                    List<Hit> hits = store.search(query, options.country, options.category,
                            options.area, type, options.limit);
                    int total = store.totalMatches(query, options.country, options.category,
                            options.area, type);
                    Output.printHits(hits, query, total, options.limit, options.format, i18n,
                            store.origin());
                }
            }
        } catch (Exception e) {
            System.err.println(i18n.t("err.load", "datos", e.getMessage()));
            return 2;
        }
        return 0;
    }

    private static String preScanLang(String[] args) {
        String lang = I18n.detect();
        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("--lang=")) {
                lang = args[i].substring("--lang=".length());
            } else if (args[i].equals("--lang") && i + 1 < args.length) {
                lang = args[i + 1];
            }
        }
        return lang;
    }

    private static Options parse(String[] args, I18n i18n) throws UsageException {
        Options o = new Options();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (arg.equals("--help") || arg.equals("-h")) {
                o.help = true;
                continue;
            }
            if (arg.equals("--version") || arg.equals("-V")) {
                o.version = true;
                continue;
            }
            if (arg.startsWith("--")) {
                String key;
                String value;
                int eq = arg.indexOf('=');
                if (eq >= 0) {
                    key = arg.substring(0, eq);
                    value = arg.substring(eq + 1);
                } else {
                    key = arg;
                    if (i + 1 >= args.length) throw new UsageException("err.missing_value", key);
                    value = args[++i];
                }
                switch (key) {
                    case "--country" -> o.country = value;
                    case "--category" -> o.category = value;
                    case "--area" -> o.area = value;
                    case "--type" -> o.type = value.toLowerCase(Locale.ROOT);
                    case "--limit" -> o.limit = parseInt(value, i18n);
                    case "--format" -> o.format = value.toLowerCase(Locale.ROOT);
                    case "--lang" -> o.lang = value.toLowerCase(Locale.ROOT);
                    case "--data" -> o.data = value;
                    case "--timeout" -> o.timeout = parseInt(value, i18n);
                    default -> throw new UsageException("err.unknown_option", key);
                }
                continue;
            }
            if (arg.startsWith("-") && arg.length() > 1) {
                throw new UsageException("err.unknown_option", arg);
            }
            if (o.command == null) {
                o.command = arg.toLowerCase(Locale.ROOT);
            } else {
                o.terms.add(arg);
            }
        }

        if (o.command == null) o.command = "help";
        if (o.command.equals("check")) o.command = "check-sources";
        if (!COMMANDS.contains(o.command)) {
            throw new UsageException("err.unknown_command", o.command);
        }
        if (!o.format.equals("table") && !o.format.equals("json") && !o.format.equals("csv")) {
            throw new UsageException("err.invalid_format", o.format);
        }
        if (!o.type.equals("all") && !o.type.equals("contacts") && !o.type.equals("people")) {
            throw new UsageException("err.invalid_type", o.type);
        }
        if (o.lang != null && !I18n.isValid(o.lang)) {
            throw new UsageException("err.invalid_lang", o.lang);
        }
        if (o.limit < 0) throw new UsageException("err.invalid_number", String.valueOf(o.limit));
        if (o.timeout < 1) throw new UsageException("err.invalid_number", String.valueOf(o.timeout));
        return o;
    }

    private static int parseInt(String value, I18n i18n) throws UsageException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new UsageException("err.invalid_number", value);
        }
    }

    private static final class Options {
        String command;
        final List<String> terms = new ArrayList<>();
        String country;
        String category;
        String area;
        String type = "all";
        String format = "table";
        String lang;
        String data;
        int limit = 50;
        int timeout = 20;
        boolean help;
        boolean version;
    }

    private static final class UsageException extends Exception {
        final String key;
        final Object[] args;

        UsageException(String key, Object... args) {
            super(key);
            this.key = key;
            this.args = args;
        }
    }
}
