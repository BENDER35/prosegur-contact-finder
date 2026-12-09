package com.prosegur.contactfinder;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Small, dependency-free translation layer for the CLI.
 * Supported languages: Spanish (es), English (en), Basque (eu) and Asturian (ast).
 */
public final class I18n {
    private final String lang;
    private final Map<String, Map<String, String>> messages = new HashMap<>();

    public I18n(String lang) {
        String normalized = lang == null ? "" : lang.toLowerCase(Locale.ROOT);
        if (!normalized.equals("es") && !normalized.equals("en")
                && !normalized.equals("eu") && !normalized.equals("ast")) {
            normalized = "es";
        }
        this.lang = normalized;
        for (String l : new String[]{"es", "en", "eu", "ast"}) {
            messages.put(l, new HashMap<>());
        }
        load();
    }

    public static String detect() {
        String env = System.getenv("LANG");
        if (env == null && System.getenv("LC_ALL") != null) {
            env = System.getenv("LC_ALL");
        }
        if (env != null) {
            String e = env.toLowerCase(Locale.ROOT);
            if (e.startsWith("eu")) return "eu";
            if (e.startsWith("ast")) return "ast";
            if (e.startsWith("en")) return "en";
        }
        return "es";
    }

    public static boolean isValid(String lang) {
        if (lang == null) return false;
        String l = lang.toLowerCase(Locale.ROOT);
        return l.equals("es") || l.equals("en") || l.equals("eu") || l.equals("ast");
    }

    public String lang() {
        return lang;
    }

    public String t(String key) {
        Map<String, String> map = messages.get(lang);
        String value = map == null ? null : map.get(key);
        if (value == null) value = messages.get("es").get(key);
        if (value == null) value = messages.get("en").get(key);
        return value == null ? key : value;
    }

    public String t(String key, Object... args) {
        String template = t(key);
        for (int i = 0; i < args.length; i++) {
            template = template.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return template;
    }

    private void p(String key, String es, String en, String eu, String ast) {
        messages.get("es").put(key, es);
        messages.get("en").put(key, en);
        messages.get("eu").put(key, eu);
        messages.get("ast").put(key, ast);
    }

    private void load() {
        p("app.title", "Prosegur Contact Finder", "Prosegur Contact Finder", "Prosegur Contact Finder", "Prosegur Contact Finder");
        p("app.subtitle",
                "Buscador de datos de contacto y personas de referencia de Prosegur",
                "Prosegur contact data and reference people finder",
                "Prosegur-en harremanetarako datu eta erreferentzia-pertsonen bilatzailea",
                "Buscador de datos de contautu y persones de referencia de Prosegur");

        p("help.usage",
                "Uso: prosegur-contact-finder <comando> [opciones] [término...]",
                "Usage: prosegur-contact-finder <command> [options] [term...]",
                "Erabilera: prosegur-contact-finder <komandoa> [aukerak] [terminoa...]",
                "Usu: prosegur-contact-finder <comandu> [opciones] [términu...]");
        p("help.commands", "Comandos:", "Commands:", "Komandoak:", "Comandos:");
        p("cmd.search", "search <término...>   Busca en contactos y personas", "search <term...>      Search contacts and people", "search <terminoa...>  Bilatu kontaktuak eta pertsonak", "search <términu...>   Busca en contactos y persones");
        p("cmd.list", "list                  Lista todos los registros", "list                  List all records", "list                  Zerrendatu erregistro guztiak", "list                  Llista tolos rexistros");
        p("cmd.contacts", "contacts              Lista o busca solo contactos", "contacts              List or search contacts only", "contacts              Zerrendatu edo bilatu kontaktuak soilik", "contacts              Llista o busca solo contactos");
        p("cmd.people", "people                Lista o busca solo personas de referencia", "people                List or search reference people only", "people                Zerrendatu edo bilatu erreferentzia-pertsonak soilik", "people                Llista o busca solo persones de referencia");
        p("cmd.sources", "sources               Muestra las fuentes oficiales", "sources               Show the official sources", "sources               Erakutsi iturri ofizialak", "sources               Amuesa les fontes oficiales");
        p("cmd.check", "check-sources         Comprueba que las URLs responden", "check-sources         Check that source URLs respond", "check-sources         Egiaztatu iturrien URLak erantzuten dutela", "check-sources         Comprueba que les URLs de les fontes respuenden");
        p("cmd.stats", "stats                 Muestra estadísticas del conjunto de datos", "stats                 Show dataset statistics", "stats                 Erakutsi datu-multzoaren estatistikak", "stats                 Amuesa estadístiques del conxuntu de datos");
        p("cmd.version", "version               Muestra la versión", "version               Show the version", "version               Erakutsi bertsioa", "version               Amuesa la versión");
        p("cmd.help", "help                  Muestra esta ayuda", "help                  Show this help", "help                  Erakutsi laguntza hau", "help                  Amuesa esta ayuda");

        p("help.options", "Opciones:", "Options:", "Aukerak:", "Opciones:");
        p("opt.country", "--country <código>    Filtra por país (ES, MX, global...)", "--country <code>      Filter by country (ES, MX, global...)", "--country <kodea>     Iragazi herrialdearen arabera (ES, MX, global...)", "--country <códigu>    Filtra per país (ES, MX, global...)");
        p("opt.category", "--category <categoría> Filtra por categoría de contacto", "--category <name>     Filter by contact category", "--category <kategoria> Iragazi kontaktu-kategoriaren arabera", "--category <categoría> Filtra per categoría de contautu");
        p("opt.area", "--area <área>         Filtra personas: board, executive, management, contact", "--area <area>         Filter people: board, executive, management, contact", "--area <arloa>        Iragazi pertsonak: board, executive, management, contact", "--area <área>         Filtra persones: board, executive, management, contact");
        p("opt.type", "--type <tipo>         all, contacts o people", "--type <type>         all, contacts or people", "--type <mota>         all, contacts edo people", "--type <tipu>         all, contacts o people");
        p("opt.limit", "--limit <n>           Máximo de resultados (0 = todos; 50 por defecto)", "--limit <n>           Maximum results (0 = all; default 50)", "--limit <n>           Gehienezko emaitzak (0 = denak; 50 lehenetsia)", "--limit <n>           Máximu de resultaos (0 = toes; 50 por defeutu)");
        p("opt.format", "--format <formato>    table, json o csv", "--format <format>     table, json or csv", "--format <formatua>   table, json edo csv", "--format <formatu>    table, json o csv");
        p("opt.lang", "--lang <idioma>       es, en, eu o ast", "--lang <language>     es, en, eu or ast", "--lang <hizkuntza>    es, en, eu edo ast", "--lang <llingua>      es, en, eu o ast");
        p("opt.data", "--data <directorio>   Directorio de datos alternativo", "--data <dir>          Alternative data directory", "--data <direktorioa>  Ordezko datu-direktorioa", "--data <direutoriu>   Direutoriu de datos alternativu");
        p("opt.timeout", "--timeout <segundos>  Tiempo máximo por fuente (20 por defecto)", "--timeout <seconds>   Timeout per source (default 20)", "--timeout <segundoak> Iturri bakoitzeko gehieneko denbora (20 lehenetsia)", "--timeout <segundos>  Tiempu máximu por fonte (20 por defeutu)");
        p("opt.help", "--help, -h            Muestra la ayuda", "--help, -h            Show help", "--help, -h            Erakutsi laguntza", "--help, -h            Amuesa l'ayuda");
        p("opt.version", "--version, -V         Muestra la versión", "--version, -V         Show version", "--version, -V         Erakutsi bertsioa", "--version, -V         Amuesa la versión");

        p("help.examples", "Ejemplos:", "Examples:", "Adibideak:", "Exemplos:");
        p("help.footer",
                "Datos de fuentes públicas. Verifica la información antes de usarla. Uso responsable.",
                "Data from public sources. Verify information before use. Use responsibly.",
                "Iturri publikoetako datuak. Egiaztatu informazioa erabili aurretik. Erabili arduratsuki.",
                "Datos de fontes públiques. Verifica la información enantes d'usala. Usu responsable.");

        p("label.type", "Tipo", "Type", "Mota", "Tipu");
        p("label.name", "Nombre", "Name", "Izena", "Nome");
        p("label.role", "Cargo o servicio", "Role or service", "Kargua edo zerbitzua", "Cargu o serviciu");
        p("label.org", "Organización", "Organization", "Erakundea", "Organización");
        p("label.country", "País", "Country", "Herrialdea", "País");
        p("label.phone", "Teléfono", "Phone", "Telefonoa", "Teléfonu");
        p("label.email", "Correo", "Email", "Helbide elektronikoa", "Corréu");
        p("label.address", "Dirección", "Address", "Helbidea", "Direición");
        p("label.source", "Fuente", "Source", "Iturria", "Fonte");
        p("label.website", "Web", "Website", "Webgunea", "Web");
        p("label.notes", "Notas", "Notes", "Oharrak", "Notes");
        p("label.title", "Título", "Title", "Izenburua", "Títulu");
        p("label.url", "URL", "URL", "URLa", "URL");
        p("label.date", "Fecha", "Date", "Data", "Fecha");
        p("label.value", "Valor", "Value", "Balioa", "Valor");
        p("label.bio", "Biografía", "Biography", "Biografia", "Biografía");

        p("type.contact", "Contacto", "Contact", "Kontaktua", "Contautu");
        p("type.person", "Persona", "Person", "Pertsona", "Persona");
        p("type.all", "Todos", "All", "Denak", "Toos");

        p("msg.no_results", "Sin resultados.", "No results.", "Ez dago emaitzarik.", "Nun hai resultaos.");
        p("msg.results", "Resultados: {0}", "Results: {0}", "Emaitzak: {0}", "Resultaos: {0}");
        p("msg.data", "Datos: {0}", "Data: {0}", "Datuak: {0}", "Datos: {0}");
        p("msg.embedded", "integrados", "embedded", "integratuak", "integraos");
        p("msg.external", "externos: {0}", "external: {0}", "kanpokoak: {0}", "esternos: {0}");
        p("msg.checking", "Comprobando {0} ...", "Checking {0} ...", "{0} egiaztatzen ...", "Comprobando {0} ...");
        p("msg.ok", "OK ({0})", "OK ({0})", "OK ({0})", "OK ({0})");
        p("msg.fail", "ERROR ({0})", "ERROR ({0})", "ERROREA ({0})", "ERROR ({0})");
        p("msg.summary",
                "Fuentes verificadas: {0} OK, {1} con error.",
                "Sources checked: {0} OK, {1} failed.",
                "Egiaztatutako iturriak: {0} OK, {1} akats.",
                "Fontes verificaes: {0} OK, {1} con error.");
        p("msg.query", "Consulta: {0}", "Query: {0}", "Kontsulta: {0}", "Consulta: {0}");
        p("msg.limit", "Mostrando {0} de {1}.", "Showing {0} of {1}.", "{0} erakusten {1}(e)tik.", "Amosando {0} de {1}.");
        p("msg.data_hint",
                "Usa --data <directorio> o la variable PROSEGUR_DATA.",
                "Use --data <dir> or the PROSEGUR_DATA environment variable.",
                "Erabili --data <direktorioa> edo PROSEGUR_DATA ingurune-aldagaia.",
                "Usa --data <direutoriu> o la variable PROSEGUR_DATA.");

        p("stats.title", "Estadísticas", "Statistics", "Estatistikak", "Estadístiques");
        p("stats.contacts", "Contactos", "Contacts", "Kontaktuak", "Contactos");
        p("stats.people", "Personas de referencia", "Reference people", "Erreferentzia-pertsonak", "Persones de referencia");
        p("stats.sources", "Fuentes", "Sources", "Iturriak", "Fontes");
        p("stats.countries", "Países", "Countries", "Herrialdeak", "Países");
        p("stats.by_country", "Por país", "By country", "Herrialdearen arabera", "Por país");
        p("stats.by_category", "Por categoría", "By category", "Kategoriaren arabera", "Por categoría");
        p("stats.by_area", "Por área", "By area", "Arloaren arabera", "Por área");

        p("err.unknown_command", "Comando desconocido: {0}", "Unknown command: {0}", "Komando ezezaguna: {0}", "Comandu desconocíu: {0}");
        p("err.unknown_option", "Opción desconocida: {0}", "Unknown option: {0}", "Aukera ezezaguna: {0}", "Opción desconocida: {0}");
        p("err.missing_value", "Falta el valor de {0}", "Missing value for {0}", "{0}(r)en balioa falta da", "Falta'l valor de {0}");
        p("err.invalid_format", "Formato no válido: {0}. Usa table, json o csv.", "Invalid format: {0}. Use table, json or csv.", "Formatua ez da baliozkoa: {0}. Erabili table, json edo csv.", "Formatu non válidu: {0}. Usa table, json o csv.");
        p("err.invalid_lang", "Idioma no válido: {0}. Usa es, en, eu o ast.", "Invalid language: {0}. Use es, en, eu or ast.", "Hizkuntza ez da baliozkoa: {0}. Erabili es, en, eu edo ast.", "Llingua non válida: {0}. Usa es, en, eu o ast.");
        p("err.invalid_type", "Tipo no válido: {0}. Usa all, contacts o people.", "Invalid type: {0}. Use all, contacts or people.", "Mota ez da baliozkoa: {0}. Erabili all, contacts edo people.", "Tipu non válidu: {0}. Usa all, contacts o people.");
        p("err.invalid_number", "Número no válido: {0}", "Invalid number: {0}", "Zenbaki ez da baliozkoa: {0}", "Número non válidu: {0}");
        p("err.data_not_found", "No se encontraron los datos. {0}", "Data not found. {0}", "Datuak ez dira aurkitu. {0}", "Nun s'atoparon los datos. {0}");
        p("err.load", "Error cargando {0}: {1}", "Error loading {0}: {1}", "Errorea {0} kargatzean: {1}", "Error cargando {0}: {1}");
        p("err.network", "Error de red: {0}", "Network error: {0}", "Sare-errorea: {0}", "Error de rede: {0}");
        p("err.hint", "Usa --help para ver la ayuda.", "Use --help for help.", "Erabili --help laguntza ikusteko.", "Usa --help pa ver l'ayuda.");

        p("example.1", "search \"Christian Gut\"", "search \"Christian Gut\"", "search \"Christian Gut\"", "search \"Christian Gut\"");
        p("example.2", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES");
        p("example.3", "people --area board --format json", "people --area board --format json", "people --area board --format json", "people --area board --format json");
        p("example.4", "contacts --country MX --format csv", "contacts --country MX --format csv", "contacts --country MX --format csv", "contacts --country MX --format csv");
        p("example.5", "check-sources", "check-sources", "check-sources", "check-sources");
        p("example.6", "stats --format json", "stats --format json", "stats --format json", "stats --format json");
    }
}
