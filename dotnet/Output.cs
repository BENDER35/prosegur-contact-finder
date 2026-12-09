using System.Text;

namespace ProsegurContactFinder;

/// <summary>Console, CSV and JSON rendering.</summary>
public static class Output
{
    public const string Version = "1.0.1";

    public static void PrintHelp(I18n i18n)
    {
        Console.WriteLine(i18n.T("app.title") + " " + Version);
        Console.WriteLine(i18n.T("app.subtitle"));
        Console.WriteLine();
        Console.WriteLine(i18n.T("help.usage"));
        Console.WriteLine();
        Console.WriteLine(i18n.T("help.commands"));
        Console.WriteLine("  " + i18n.T("cmd.search"));
        Console.WriteLine("  " + i18n.T("cmd.list"));
        Console.WriteLine("  " + i18n.T("cmd.contacts"));
        Console.WriteLine("  " + i18n.T("cmd.people"));
        Console.WriteLine("  " + i18n.T("cmd.sources"));
        Console.WriteLine("  " + i18n.T("cmd.check"));
        Console.WriteLine("  " + i18n.T("cmd.stats"));
        Console.WriteLine("  " + i18n.T("cmd.version"));
        Console.WriteLine("  " + i18n.T("cmd.help"));
        Console.WriteLine();
        Console.WriteLine(i18n.T("help.options"));
        Console.WriteLine("  " + i18n.T("opt.country"));
        Console.WriteLine("  " + i18n.T("opt.category"));
        Console.WriteLine("  " + i18n.T("opt.area"));
        Console.WriteLine("  " + i18n.T("opt.type"));
        Console.WriteLine("  " + i18n.T("opt.limit"));
        Console.WriteLine("  " + i18n.T("opt.format"));
        Console.WriteLine("  " + i18n.T("opt.lang"));
        Console.WriteLine("  " + i18n.T("opt.data"));
        Console.WriteLine("  " + i18n.T("opt.timeout"));
        Console.WriteLine("  " + i18n.T("opt.help"));
        Console.WriteLine("  " + i18n.T("opt.version"));
        Console.WriteLine();
        Console.WriteLine(i18n.T("help.examples"));
        for (var i = 1; i <= 6; i++)
            Console.WriteLine("  prosegur-contact-finder " + i18n.T("example." + i));
        Console.WriteLine();
        Console.WriteLine(i18n.T("help.footer"));
    }

    public static void PrintVersion(I18n i18n)
    {
        Console.WriteLine(i18n.T("app.title") + " " + Version);
    }

    public static void PrintHits(List<Models.Hit> hits, string query, int total, int limit,
        string format, I18n i18n, string origin)
    {
        switch (format)
        {
            case "json":
                PrintHitsJson(hits, query, total, origin);
                break;
            case "csv":
                PrintHitsCsv(hits);
                break;
            default:
                PrintHitsTable(hits, query, total, limit, i18n, origin);
                break;
        }
    }

    private static void PrintHitsTable(List<Models.Hit> hits, string query, int total,
        int limit, I18n i18n, string origin)
    {
        Console.WriteLine(i18n.T("msg.data", FormatOrigin(origin, i18n)));
        if (!string.IsNullOrWhiteSpace(query)) Console.WriteLine(i18n.T("msg.query", query));
        Console.WriteLine(i18n.T("msg.results", total));
        if (total > hits.Count && limit > 0)
            Console.WriteLine(i18n.T("msg.limit", hits.Count, total));
        if (hits.Count == 0)
        {
            Console.WriteLine(i18n.T("msg.no_results"));
            return;
        }
        Console.WriteLine();

        var headers = new[]
        {
            i18n.T("label.type"), i18n.T("label.name"), i18n.T("label.role"),
            i18n.T("label.org"), i18n.T("label.country"), i18n.T("label.phone"),
            i18n.T("label.email"), i18n.T("label.address"), i18n.T("label.source")
        };
        var max = new[] { 9, 32, 30, 24, 12, 22, 30, 40, 34 };
        var rows = new List<string[]>();
        foreach (var hit in hits)
        {
            rows.Add(new[]
            {
                hit.Type == "contact" ? i18n.T("type.contact") : i18n.T("type.person"),
                hit.Name, hit.Role, hit.Organization,
                string.IsNullOrWhiteSpace(hit.Country) ? hit.CountryCode : hit.Country,
                hit.Phone, hit.Email,
                string.IsNullOrWhiteSpace(hit.Address) ? hit.City : hit.Address,
                hit.SourceUrl
            });
        }
        PrintTable(headers, rows, max);
    }

    private static void PrintHitsCsv(List<Models.Hit> hits)
    {
        Console.WriteLine("type,id,name,role,organization,country_code,country,category,phone,email,address,city,website,source_url,notes,bio");
        foreach (var hit in hits)
        {
            Console.WriteLine(string.Join(",",
                Csv.Quote(hit.Type), Csv.Quote(hit.Id), Csv.Quote(hit.Name),
                Csv.Quote(hit.Role), Csv.Quote(hit.Organization),
                Csv.Quote(hit.CountryCode), Csv.Quote(hit.Country),
                Csv.Quote(hit.Category), Csv.Quote(hit.Phone), Csv.Quote(hit.Email),
                Csv.Quote(hit.Address), Csv.Quote(hit.City), Csv.Quote(hit.Website),
                Csv.Quote(hit.SourceUrl), Csv.Quote(hit.Notes), Csv.Quote(hit.Bio)));
        }
    }

    private static void PrintHitsJson(List<Models.Hit> hits, string query, int total, string origin)
    {
        var sb = new StringBuilder();
        sb.Append("{\n");
        sb.Append("  \"query\": ").Append(JsonString(query)).Append(",\n");
        sb.Append("  \"count\": ").Append(total).Append(",\n");
        sb.Append("  \"data_origin\": ").Append(JsonString(origin)).Append(",\n");
        sb.Append("  \"results\": [\n");
        for (var i = 0; i < hits.Count; i++)
        {
            var hit = hits[i];
            var obj = new (string Key, string Value)[]
            {
                ("type", hit.Type), ("id", hit.Id), ("name", hit.Name),
                ("role", hit.Role), ("organization", hit.Organization),
                ("country_code", hit.CountryCode), ("country", hit.Country),
                ("category", hit.Category), ("phone", hit.Phone), ("email", hit.Email),
                ("address", hit.Address), ("city", hit.City), ("website", hit.Website),
                ("source_url", hit.SourceUrl), ("notes", hit.Notes), ("bio", hit.Bio)
            };
            AppendJsonObject(sb, obj, "    ");
            if (i + 1 < hits.Count) sb.Append(',');
            sb.Append('\n');
        }
        sb.Append("  ]\n");
        sb.Append("}\n");
        Console.Write(sb.ToString());
    }

    public static void PrintSources(IReadOnlyList<Models.Source> sources, string format, I18n i18n)
    {
        if (format == "json")
        {
            var sb = new StringBuilder("[\n");
            for (var i = 0; i < sources.Count; i++)
            {
                var s = sources[i];
                var obj = new (string Key, string Value)[]
                {
                    ("id", s.Id), ("title", s.Title), ("url", s.Url),
                    ("type", s.Type), ("last_checked", s.LastChecked), ("notes", s.Notes)
                };
                AppendJsonObject(sb, obj, "  ");
                if (i + 1 < sources.Count) sb.Append(',');
                sb.Append('\n');
            }
            sb.Append("]\n");
            Console.Write(sb.ToString());
            return;
        }
        if (format == "csv")
        {
            Console.WriteLine("id,title,url,type,last_checked,notes");
            foreach (var s in sources)
            {
                Console.WriteLine(string.Join(",",
                    Csv.Quote(s.Id), Csv.Quote(s.Title), Csv.Quote(s.Url),
                    Csv.Quote(s.Type), Csv.Quote(s.LastChecked), Csv.Quote(s.Notes)));
            }
            return;
        }
        var headers = new[] { i18n.T("label.title"), i18n.T("label.url"), i18n.T("label.type"), i18n.T("label.date") };
        var rows = new List<string[]>();
        foreach (var s in sources)
            rows.Add(new[] { s.Title, s.Url, s.Type, s.LastChecked });
        PrintTable(headers, rows, new[] { 44, 62, 12, 12 });
    }

    public static void PrintStats(Models.Dataset ds, string format, I18n i18n)
    {
        var countries = DataStore.Counts(ds.Contacts.Select(c =>
            string.IsNullOrWhiteSpace(c.Country) ? c.CountryCode : c.Country));
        var categories = DataStore.Counts(ds.Contacts.Select(c => c.Category));
        var areas = DataStore.Counts(ds.People.Select(p => p.Area));

        if (format == "json")
        {
            var sb = new StringBuilder("{\n");
            sb.Append("  \"contacts\": ").Append(ds.Contacts.Count).Append(",\n");
            sb.Append("  \"people\": ").Append(ds.People.Count).Append(",\n");
            sb.Append("  \"sources\": ").Append(ds.Sources.Count).Append(",\n");
            sb.Append("  \"countries\": ");
            AppendJsonCountMap(sb, countries, "  ");
            sb.Append(",\n  \"categories\": ");
            AppendJsonCountMap(sb, categories, "  ");
            sb.Append(",\n  \"areas\": ");
            AppendJsonCountMap(sb, areas, "  ");
            sb.Append("\n}\n");
            Console.Write(sb.ToString());
            return;
        }
        if (format == "csv")
        {
            Console.WriteLine("metric,key,value");
            Console.WriteLine("contacts,," + ds.Contacts.Count);
            Console.WriteLine("people,," + ds.People.Count);
            Console.WriteLine("sources,," + ds.Sources.Count);
            foreach (var e in countries)
                Console.WriteLine("country," + Csv.Quote(e.Key) + "," + e.Value);
            foreach (var e in categories)
                Console.WriteLine("category," + Csv.Quote(e.Key) + "," + e.Value);
            foreach (var e in areas)
                Console.WriteLine("area," + Csv.Quote(e.Key) + "," + e.Value);
            return;
        }

        Console.WriteLine(i18n.T("stats.title"));
        Console.WriteLine(i18n.T("stats.contacts") + ": " + ds.Contacts.Count);
        Console.WriteLine(i18n.T("stats.people") + ": " + ds.People.Count);
        Console.WriteLine(i18n.T("stats.sources") + ": " + ds.Sources.Count);
        Console.WriteLine(i18n.T("stats.countries") + ": " + countries.Count);
        Console.WriteLine();
        PrintCountMap(i18n.T("stats.by_country"), countries);
        PrintCountMap(i18n.T("stats.by_category"), categories);
        PrintCountMap(i18n.T("stats.by_area"), areas);
    }

    public static void PrintCheckResults(List<Models.CheckResult> results, I18n i18n)
    {
        var ok = 0;
        foreach (var r in results)
        {
            if (r.Ok)
            {
                ok++;
                Console.WriteLine("[" + i18n.T("msg.ok", r.Status) + "] " + r.Title + " - " + r.Url);
            }
            else
            {
                var reason = string.IsNullOrWhiteSpace(r.Error) ? r.Status.ToString() : r.Error;
                Console.WriteLine("[" + i18n.T("msg.fail", reason) + "] " + r.Title + " - " + r.Url);
            }
        }
        Console.WriteLine();
        Console.WriteLine(i18n.T("msg.summary", ok, results.Count - ok));
    }

    private static string FormatOrigin(string origin, I18n i18n)
    {
        if (string.IsNullOrWhiteSpace(origin)) return i18n.T("msg.embedded");
        if (origin == "embedded") return i18n.T("msg.embedded");
        if (origin.StartsWith("external: ", StringComparison.Ordinal))
            return i18n.T("msg.external", origin["external: ".Length..]);
        return origin;
    }

    private static void PrintTable(string[] headers, List<string[]> rows, int[] max)
    {
        var n = headers.Length;
        var widths = new int[n];
        for (var i = 0; i < n; i++)
        {
            widths[i] = Math.Min(max[i], Math.Max(3, headers[i].Length));
            foreach (var row in rows)
                widths[i] = Math.Max(widths[i], Math.Min(max[i], Safe(row[i]).Length));
        }
        var header = new StringBuilder();
        var sep = new StringBuilder();
        for (var i = 0; i < n; i++)
        {
            if (i > 0)
            {
                header.Append(" | ");
                sep.Append("-+-");
            }
            header.Append(Pad(headers[i], widths[i]));
            sep.Append('-', widths[i]);
        }
        Console.WriteLine(header.ToString());
        Console.WriteLine(sep.ToString());
        foreach (var row in rows)
        {
            var line = new StringBuilder();
            for (var i = 0; i < n; i++)
            {
                if (i > 0) line.Append(" | ");
                line.Append(Pad(Truncate(Safe(row[i]), widths[i]), widths[i]));
            }
            Console.WriteLine(line.ToString());
        }
    }

    private static void PrintCountMap(string title, Dictionary<string, int> counts)
    {
        Console.WriteLine(title + ":");
        foreach (var e in counts)
            Console.WriteLine("  " + e.Key + ": " + e.Value);
        Console.WriteLine();
    }

    private static void AppendJsonCountMap(StringBuilder sb, Dictionary<string, int> map, string indent)
    {
        sb.Append("{\n");
        var i = 0;
        foreach (var e in map)
        {
            sb.Append(indent).Append("  ").Append(JsonString(e.Key)).Append(": ").Append(e.Value);
            if (++i < map.Count) sb.Append(',');
            sb.Append('\n');
        }
        sb.Append(indent).Append('}');
    }

    private static void AppendJsonObject(StringBuilder sb, (string Key, string Value)[] obj, string indent)
    {
        sb.Append(indent).Append("{\n");
        for (var i = 0; i < obj.Length; i++)
        {
            sb.Append(indent).Append("  ").Append(JsonString(obj[i].Key)).Append(": ")
                .Append(JsonString(obj[i].Value));
            if (i + 1 < obj.Length) sb.Append(',');
            sb.Append('\n');
        }
        sb.Append(indent).Append('}');
    }

    private static string JsonString(string? value)
    {
        value ??= "";
        var sb = new StringBuilder(value.Length + 2);
        sb.Append('"');
        foreach (var c in value)
        {
            switch (c)
            {
                case '"': sb.Append("\\\""); break;
                case '\\': sb.Append("\\\\"); break;
                case '\b': sb.Append("\\b"); break;
                case '\f': sb.Append("\\f"); break;
                case '\n': sb.Append("\\n"); break;
                case '\r': sb.Append("\\r"); break;
                case '\t': sb.Append("\\t"); break;
                default:
                    if (c < 0x20) sb.Append("\\u").Append(((int)c).ToString("x4"));
                    else sb.Append(c);
                    break;
            }
        }
        sb.Append('"');
        return sb.ToString();
    }

    private static string Pad(string value, int width)
    {
        var s = Truncate(value, width);
        if (s.Length >= width) return s;
        return s + new string(' ', width - s.Length);
    }

    private static string Truncate(string value, int width)
    {
        var s = Safe(value);
        if (s.Length <= width) return s;
        if (width <= 1) return s[..width];
        return s[..(width - 1)] + "…";
    }

    private static string Safe(string? value) =>
        (value ?? "").Replace('\n', ' ').Replace('\r', ' ');
}
