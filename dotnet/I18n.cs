using System.Globalization;

namespace ProsegurContactFinder;

/// <summary>Small, dependency-free translation layer for the CLI.</summary>
public sealed class I18n
{
    private readonly string _lang;
    private readonly Dictionary<string, Dictionary<string, string>> _messages = new();

    public I18n(string? lang)
    {
        var normalized = (lang ?? "").ToLowerInvariant();
        if (normalized is not ("es" or "en" or "eu" or "ast")) normalized = "es";
        _lang = normalized;
        foreach (var l in new[] { "es", "en", "eu", "ast" })
            _messages[l] = new Dictionary<string, string>();
        Load();
    }

    public static string Detect()
    {
        var env = Environment.GetEnvironmentVariable("LANG")
                  ?? Environment.GetEnvironmentVariable("LC_ALL");
        if (!string.IsNullOrWhiteSpace(env))
        {
            var e = env.ToLowerInvariant();
            if (e.StartsWith("eu", StringComparison.Ordinal)) return "eu";
            if (e.StartsWith("ast", StringComparison.Ordinal)) return "ast";
            if (e.StartsWith("en", StringComparison.Ordinal)) return "en";
        }
        return "es";
    }

    public static bool IsValid(string? lang) =>
        lang is not null && lang.ToLowerInvariant() is "es" or "en" or "eu" or "ast";

    public string Lang => _lang;

    public string T(string key)
    {
        if (_messages.TryGetValue(_lang, out var map) && map.TryGetValue(key, out var value))
            return value;
        if (_messages["es"].TryGetValue(key, out value)) return value;
        if (_messages["en"].TryGetValue(key, out value)) return value;
        return key;
    }

    public string T(string key, params object[] args)
    {
        var template = T(key);
        for (var i = 0; i < args.Length; i++)
            template = template.Replace("{" + i + "}", Convert.ToString(args[i], CultureInfo.InvariantCulture) ?? "");
        return template;
    }

    private void P(string key, string es, string en, string eu, string ast)
    {
        _messages["es"][key] = es;
        _messages["en"][key] = en;
        _messages["eu"][key] = eu;
        _messages["ast"][key] = ast;
    }

    private void Load()
    {
        P("app.title", "Prosegur Contact Finder", "Prosegur Contact Finder", "Prosegur Contact Finder", "Prosegur Contact Finder");
        P("app.subtitle",
            "Buscador de datos de contacto y personas de referencia de Prosegur",
            "Prosegur contact data and reference people finder",
            "Prosegur-en harremanetarako datu eta erreferentzia-pertsonen bilatzailea",
            "Buscador de datos de contautu y persones de referencia de Prosegur");

        P("help.usage",
            "Uso: prosegur-contact-finder <comando> [opciones] [término...]",
            "Usage: prosegur-contact-finder <command> [options] [term...]",
            "Erabilera: prosegur-contact-finder <komandoa> [aukerak] [terminoa...]",
            "Usu: prosegur-contact-finder <comandu> [opciones] [términu...]");
        P("help.commands", "Comandos:", "Commands:", "Komandoak:", "Comandos:");
        P("cmd.search", "search <término...>   Busca en contactos y personas", "search <term...>      Search contacts and people", "search <terminoa...>  Bilatu kontaktuak eta pertsonak", "search <términu...>   Busca en contactos y persones");
        P("cmd.list", "list                  Lista todos los registros", "list                  List all records", "list                  Zerrendatu erregistro guztiak", "list                  Llista tolos rexistros");
        P("cmd.contacts", "contacts              Lista o busca solo contactos", "contacts              List or search contacts only", "contacts              Zerrendatu edo bilatu kontaktuak soilik", "contacts              Llista o busca solo contactos");
        P("cmd.people", "people                Lista o busca solo personas de referencia", "people                List or search reference people only", "people                Zerrendatu edo bilatu erreferentzia-pertsonak soilik", "people                Llista o busca solo persones de referencia");
        P("cmd.sources", "sources               Muestra las fuentes oficiales", "sources               Show the official sources", "sources               Erakutsi iturri ofizialak", "sources               Amuesa les fontes oficiales");
        P("cmd.check", "check-sources         Comprueba que las URLs responden", "check-sources         Check that source URLs respond", "check-sources         Egiaztatu iturrien URLak erantzuten dutela", "check-sources         Comprueba que les URLs de les fontes respuenden");
        P("cmd.stats", "stats                 Muestra estadísticas del conjunto de datos", "stats                 Show dataset statistics", "stats                 Erakutsi datu-multzoaren estatistikak", "stats                 Amuesa estadístiques del conxuntu de datos");
        P("cmd.version", "version               Muestra la versión", "version               Show the version", "version               Erakutsi bertsioa", "version               Amuesa la versión");
        P("cmd.help", "help                  Muestra esta ayuda", "help                  Show this help", "help                  Erakutsi laguntza hau", "help                  Amuesa esta ayuda");

        P("help.options", "Opciones:", "Options:", "Aukerak:", "Opciones:");
        P("opt.country", "--country <código>    Filtra por país (ES, MX, global...)", "--country <code>      Filter by country (ES, MX, global...)", "--country <kodea>     Iragazi herrialdearen arabera (ES, MX, global...)", "--country <códigu>    Filtra per país (ES, MX, global...)");
        P("opt.category", "--category <categoría> Filtra por categoría de contacto", "--category <name>     Filter by contact category", "--category <kategoria> Iragazi kontaktu-kategoriaren arabera", "--category <categoría> Filtra per categoría de contautu");
        P("opt.area", "--area <área>         Filtra personas: board, executive, management, contact", "--area <area>         Filter people: board, executive, management, contact", "--area <arloa>        Iragazi pertsonak: board, executive, management, contact", "--area <área>         Filtra persones: board, executive, management, contact");
        P("opt.type", "--type <tipo>         all, contacts o people", "--type <type>         all, contacts or people", "--type <mota>         all, contacts edo people", "--type <tipu>         all, contacts o people");
        P("opt.limit", "--limit <n>           Máximo de resultados (0 = todos; 50 por defecto)", "--limit <n>           Maximum results (0 = all; default 50)", "--limit <n>           Gehienezko emaitzak (0 = denak; 50 lehenetsia)", "--limit <n>           Máximu de resultaos (0 = toes; 50 por defeutu)");
        P("opt.format", "--format <formato>    table, json o csv", "--format <format>     table, json or csv", "--format <formatua>   table, json edo csv", "--format <formatu>    table, json o csv");
        P("opt.lang", "--lang <idioma>       es, en, eu o ast", "--lang <language>     es, en, eu or ast", "--lang <hizkuntza>    es, en, eu edo ast", "--lang <llingua>      es, en, eu o ast");
        P("opt.data", "--data <directorio>   Directorio de datos alternativo", "--data <dir>          Alternative data directory", "--data <direktorioa>  Ordezko datu-direktorioa", "--data <direutoriu>   Direutoriu de datos alternativu");
        P("opt.timeout", "--timeout <segundos>  Tiempo máximo por fuente (20 por defecto)", "--timeout <seconds>   Timeout per source (default 20)", "--timeout <segundoak> Iturri bakoitzeko gehieneko denbora (20 lehenetsia)", "--timeout <segundos>  Tiempu máximu por fonte (20 por defeutu)");
        P("opt.help", "--help, -h            Muestra la ayuda", "--help, -h            Show help", "--help, -h            Erakutsi laguntza", "--help, -h            Amuesa l'ayuda");
        P("opt.version", "--version, -V         Muestra la versión", "--version, -V         Show version", "--version, -V         Erakutsi bertsioa", "--version, -V         Amuesa la versión");

        P("help.examples", "Ejemplos:", "Examples:", "Adibideak:", "Exemplos:");
        P("help.footer",
            "Datos de fuentes públicas. Verifica la información antes de usarla. Uso responsable.",
            "Data from public sources. Verify information before use. Use responsibly.",
            "Iturri publikoetako datuak. Egiaztatu informazioa erabili aurretik. Erabili arduratsuki.",
            "Datos de fontes públiques. Verifica la información enantes d'usala. Usu responsable.");

        P("label.type", "Tipo", "Type", "Mota", "Tipu");
        P("label.name", "Nombre", "Name", "Izena", "Nome");
        P("label.role", "Cargo o servicio", "Role or service", "Kargua edo zerbitzua", "Cargu o serviciu");
        P("label.org", "Organización", "Organization", "Erakundea", "Organización");
        P("label.country", "País", "Country", "Herrialdea", "País");
        P("label.phone", "Teléfono", "Phone", "Telefonoa", "Teléfonu");
        P("label.email", "Correo", "Email", "Helbide elektronikoa", "Corréu");
        P("label.address", "Dirección", "Address", "Helbidea", "Direición");
        P("label.source", "Fuente", "Source", "Iturria", "Fonte");
        P("label.website", "Web", "Website", "Webgunea", "Web");
        P("label.notes", "Notas", "Notes", "Oharrak", "Notes");
        P("label.title", "Título", "Title", "Izenburua", "Títulu");
        P("label.url", "URL", "URL", "URLa", "URL");
        P("label.date", "Fecha", "Date", "Data", "Fecha");
        P("label.value", "Valor", "Value", "Balioa", "Valor");
        P("label.bio", "Biografía", "Biography", "Biografia", "Biografía");

        P("type.contact", "Contacto", "Contact", "Kontaktua", "Contautu");
        P("type.person", "Persona", "Person", "Pertsona", "Persona");
        P("type.all", "Todos", "All", "Denak", "Toos");

        P("msg.no_results", "Sin resultados.", "No results.", "Ez dago emaitzarik.", "Nun hai resultaos.");
        P("msg.results", "Resultados: {0}", "Results: {0}", "Emaitzak: {0}", "Resultaos: {0}");
        P("msg.data", "Datos: {0}", "Data: {0}", "Datuak: {0}", "Datos: {0}");
        P("msg.embedded", "integrados", "embedded", "integratuak", "integraos");
        P("msg.external", "externos: {0}", "external: {0}", "kanpokoak: {0}", "esternos: {0}");
        P("msg.checking", "Comprobando {0} ...", "Checking {0} ...", "{0} egiaztatzen ...", "Comprobando {0} ...");
        P("msg.ok", "OK ({0})", "OK ({0})", "OK ({0})", "OK ({0})");
        P("msg.fail", "ERROR ({0})", "ERROR ({0})", "ERROREA ({0})", "ERROR ({0})");
        P("msg.summary",
            "Fuentes verificadas: {0} OK, {1} con error.",
            "Sources checked: {0} OK, {1} failed.",
            "Egiaztatutako iturriak: {0} OK, {1} akats.",
            "Fontes verificaes: {0} OK, {1} con error.");
        P("msg.query", "Consulta: {0}", "Query: {0}", "Kontsulta: {0}", "Consulta: {0}");
        P("msg.limit", "Mostrando {0} de {1}.", "Showing {0} of {1}.", "{0} erakusten {1}(e)tik.", "Amosando {0} de {1}.");
        P("msg.data_hint",
            "Usa --data <directorio> o la variable PROSEGUR_DATA.",
            "Use --data <dir> or the PROSEGUR_DATA environment variable.",
            "Erabili --data <direktorioa> edo PROSEGUR_DATA ingurune-aldagaia.",
            "Usa --data <direutoriu> o la variable PROSEGUR_DATA.");

        P("stats.title", "Estadísticas", "Statistics", "Estatistikak", "Estadístiques");
        P("stats.contacts", "Contactos", "Contacts", "Kontaktuak", "Contactos");
        P("stats.people", "Personas de referencia", "Reference people", "Erreferentzia-pertsonak", "Persones de referencia");
        P("stats.sources", "Fuentes", "Sources", "Iturriak", "Fontes");
        P("stats.countries", "Países", "Countries", "Herrialdeak", "Países");
        P("stats.by_country", "Por país", "By country", "Herrialdearen arabera", "Por país");
        P("stats.by_category", "Por categoría", "By category", "Kategoriaren arabera", "Por categoría");
        P("stats.by_area", "Por área", "By area", "Arloaren arabera", "Por área");

        P("err.unknown_command", "Comando desconocido: {0}", "Unknown command: {0}", "Komando ezezaguna: {0}", "Comandu desconocíu: {0}");
        P("err.unknown_option", "Opción desconocida: {0}", "Unknown option: {0}", "Aukera ezezaguna: {0}", "Opción desconocida: {0}");
        P("err.missing_value", "Falta el valor de {0}", "Missing value for {0}", "{0}(r)en balioa falta da", "Falta'l valor de {0}");
        P("err.invalid_format", "Formato no válido: {0}. Usa table, json o csv.", "Invalid format: {0}. Use table, json or csv.", "Formatua ez da baliozkoa: {0}. Erabili table, json edo csv.", "Formatu non válidu: {0}. Usa table, json o csv.");
        P("err.invalid_lang", "Idioma no válido: {0}. Usa es, en, eu o ast.", "Invalid language: {0}. Use es, en, eu or ast.", "Hizkuntza ez da baliozkoa: {0}. Erabili es, en, eu edo ast.", "Llingua non válida: {0}. Usa es, en, eu o ast.");
        P("err.invalid_type", "Tipo no válido: {0}. Usa all, contacts o people.", "Invalid type: {0}. Use all, contacts or people.", "Mota ez da baliozkoa: {0}. Erabili all, contacts edo people.", "Tipu non válidu: {0}. Usa all, contacts o people.");
        P("err.invalid_number", "Número no válido: {0}", "Invalid number: {0}", "Zenbaki ez da baliozkoa: {0}", "Número non válidu: {0}");
        P("err.data_not_found", "No se encontraron los datos. {0}", "Data not found. {0}", "Datuak ez dira aurkitu. {0}", "Nun s'atoparon los datos. {0}");
        P("err.load", "Error cargando {0}: {1}", "Error loading {0}: {1}", "Errorea {0} kargatzean: {1}", "Error cargando {0}: {1}");
        P("err.network", "Error de red: {0}", "Network error: {0}", "Sare-errorea: {0}", "Error de rede: {0}");
        P("err.hint", "Usa --help para ver la ayuda.", "Use --help for help.", "Erabili --help laguntza ikusteko.", "Usa --help pa ver l'ayuda.");

        P("example.1", "search \"Christian Gut\"", "search \"Christian Gut\"", "search \"Christian Gut\"", "search \"Christian Gut\"");
        P("example.2", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES", "search Madrid --type contacts --country ES");
        P("example.3", "people --area board --format json", "people --area board --format json", "people --area board --format json", "people --area board --format json");
        P("example.4", "contacts --country MX --format csv", "contacts --country MX --format csv", "contacts --country MX --format csv", "contacts --country MX --format csv");
        P("example.5", "check-sources", "check-sources", "check-sources", "check-sources");
        P("example.6", "stats --format json", "stats --format json", "stats --format json", "stats --format json");
    }
}
