using System.Globalization;
using System.Reflection;
using System.Text;

namespace ProsegurContactFinder;

/// <summary>Loads and searches the bundled public data set.</summary>
public sealed class DataStore
{
    private readonly List<Models.Contact> _contacts;
    private readonly List<Models.Person> _people;
    private readonly List<Models.Source> _sources;
    private readonly string _origin;

    private DataStore(List<Models.Contact> contacts, List<Models.Person> people,
        List<Models.Source> sources, string origin)
    {
        _contacts = contacts;
        _people = people;
        _sources = sources;
        _origin = origin;
    }

    public static DataStore Load(string? explicitDataDir)
    {
        var external = ResolveDataDir(explicitDataDir);
        var origins = new List<string>();

        var contacts = new List<Models.Contact>();
        var contactRows = ReadTable("contacts.csv", external, origins);
        if (contactRows.Count > 0)
        {
            var h = Header(contactRows[0]);
            for (var i = 1; i < contactRows.Count; i++)
            {
                var r = contactRows[i];
                contacts.Add(new Models.Contact(
                    Get(r, h, "id"), Get(r, h, "country_code"), Get(r, h, "country"),
                    Get(r, h, "organization"), Get(r, h, "category"), Get(r, h, "name"),
                    Get(r, h, "service"), Get(r, h, "phone"), Get(r, h, "email"),
                    Get(r, h, "address"), Get(r, h, "city"), Get(r, h, "website"),
                    Get(r, h, "source_url"), Get(r, h, "notes")));
            }
        }

        var people = new List<Models.Person>();
        var peopleRows = ReadTable("people.csv", external, origins);
        if (peopleRows.Count > 0)
        {
            var h = Header(peopleRows[0]);
            for (var i = 1; i < peopleRows.Count; i++)
            {
                var r = peopleRows[i];
                people.Add(new Models.Person(
                    Get(r, h, "id"), Get(r, h, "name"), Get(r, h, "role"),
                    Get(r, h, "organization"), Get(r, h, "country_code"), Get(r, h, "country"),
                    Get(r, h, "area"), Get(r, h, "email"), Get(r, h, "phone"),
                    Get(r, h, "address"), Get(r, h, "website"), Get(r, h, "source_url"),
                    Get(r, h, "bio"), Get(r, h, "notes")));
            }
        }

        var sources = new List<Models.Source>();
        var sourceRows = ReadTable("sources.csv", external, origins);
        if (sourceRows.Count > 0)
        {
            var h = Header(sourceRows[0]);
            for (var i = 1; i < sourceRows.Count; i++)
            {
                var r = sourceRows[i];
                sources.Add(new Models.Source(
                    Get(r, h, "id"), Get(r, h, "title"), Get(r, h, "url"),
                    Get(r, h, "type"), Get(r, h, "last_checked"), Get(r, h, "notes")));
            }
        }

        string origin;
        var allExternal = origins.Count > 0 && origins.All(o => o == "external");
        var allEmbedded = origins.Count > 0 && origins.All(o => o == "embedded");
        if (allExternal) origin = "external: " + external;
        else if (allEmbedded) origin = "embedded";
        else origin = "mixed";
        return new DataStore(contacts, people, sources, origin);
    }

    public Models.Dataset Dataset() => new(_contacts, _people, _sources, _origin);

    public IReadOnlyList<Models.Contact> Contacts => _contacts;
    public IReadOnlyList<Models.Person> People => _people;
    public IReadOnlyList<Models.Source> Sources => _sources;
    public string Origin => _origin;

    public List<Models.Hit> AllHits()
    {
        var hits = new List<Models.Hit>();
        foreach (var c in _contacts)
        {
            hits.Add(new Models.Hit("contact", c.Id, c.Name, c.Service, c.Organization,
                c.CountryCode, c.Country, c.Category, c.Phone, c.Email,
                c.Address, c.City, c.Website, c.SourceUrl, c.Notes, ""));
        }
        foreach (var p in _people)
        {
            hits.Add(new Models.Hit("person", p.Id, p.Name, p.Role, p.Organization,
                p.CountryCode, p.Country, p.Area, p.Phone, p.Email,
                p.Address, "", p.Website, p.SourceUrl, p.Notes, p.Bio));
        }
        return hits;
    }

    public List<Models.Hit> Search(string? query, string? country, string? category,
        string? area, string? type, int limit)
    {
        var normalizedType = (type ?? "all").ToLowerInvariant();
        var terms = SplitTerms(query);
        var result = new List<Models.Hit>();
        foreach (var hit in AllHits())
        {
            if (normalizedType == "contacts" && hit.Type != "contact") continue;
            if (normalizedType == "people" && hit.Type != "person") continue;
            if (!MatchesCountry(hit, country)) continue;
            if (hit.Type == "contact" && !MatchesValue(hit.Category, category)) continue;
            if (hit.Type == "person" && !MatchesValue(hit.Category, area)) continue;
            if (!MatchesTerms(hit, terms)) continue;
            result.Add(hit);
        }
        result.Sort((a, b) =>
        {
            var byType = (a.Type == "contact" ? 0 : 1).CompareTo(b.Type == "contact" ? 0 : 1);
            if (byType != 0) return byType;
            var byName = string.CompareOrdinal(Normalize(a.Name), Normalize(b.Name));
            if (byName != 0) return byName;
            return string.CompareOrdinal(Normalize(a.Organization), Normalize(b.Organization));
        });
        if (limit > 0 && result.Count > limit)
            return result.GetRange(0, limit);
        return result;
    }

    public int TotalMatches(string? query, string? country, string? category,
        string? area, string? type) => Search(query, country, category, area, type, 0).Count;

    private static bool MatchesCountry(Models.Hit hit, string? country)
    {
        if (string.IsNullOrWhiteSpace(country)) return true;
        var f = Normalize(country);
        var code = Normalize(hit.CountryCode);
        var name = Normalize(hit.Country);
        // Short codes (ES, US, UK...) must match exactly so that "ES" does not
        // match "Estados Unidos" as a substring.
        return f == code || f == name || (f.Length >= 3 && name.Contains(f, StringComparison.Ordinal))
            || (hit.Type == "person" && f == "global" && code == "global");
    }

    private static bool MatchesValue(string? value, string? filter)
    {
        if (string.IsNullOrWhiteSpace(filter)) return true;
        var v = Normalize(value);
        var f = Normalize(filter);
        return v == f || v.Contains(f);
    }

    private static bool MatchesTerms(Models.Hit hit, List<string> terms)
    {
        if (terms.Count == 0) return true;
        var haystack = Normalize(string.Join(" ",
            hit.Id, hit.Name, hit.Role, hit.Organization, hit.CountryCode,
            hit.Country, hit.Category, hit.Phone, hit.Email, hit.Address,
            hit.City, hit.Website, hit.SourceUrl, hit.Notes, hit.Bio));
        foreach (var term in terms)
        {
            if (!haystack.Contains(Normalize(term), StringComparison.Ordinal)) return false;
        }
        return true;
    }

    public static List<string> SplitTerms(string? query)
    {
        var terms = new List<string>();
        if (query is null) return terms;
        foreach (var part in query.Trim().Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries))
        {
            if (!string.IsNullOrWhiteSpace(part)) terms.Add(part);
        }
        return terms;
    }

    public static string Normalize(string? value)
    {
        if (value is null) return "";
        var decomposed = value.Normalize(NormalizationForm.FormD);
        var sb = new StringBuilder(decomposed.Length);
        foreach (var c in decomposed)
        {
            if (CharUnicodeInfo.GetUnicodeCategory(c) != System.Globalization.UnicodeCategory.NonSpacingMark)
                sb.Append(char.ToLowerInvariant(c));
        }
        return sb.ToString();
    }

    public static Dictionary<string, int> Counts(IEnumerable<string?> values)
    {
        var counts = new Dictionary<string, int>();
        foreach (var value in values)
        {
            var key = string.IsNullOrWhiteSpace(value) ? "(sin dato)" : value;
            counts[key] = counts.TryGetValue(key, out var n) ? n + 1 : 1;
        }
        return counts
            .OrderByDescending(e => e.Value)
            .ThenBy(e => e.Key, StringComparer.OrdinalIgnoreCase)
            .ToDictionary(e => e.Key, e => e.Value);
    }

    private static List<List<string>> ReadTable(string name, string? external, List<string> origins)
    {
        if (external is not null)
        {
            var file = Path.Combine(external, name);
            if (File.Exists(file))
            {
                origins.Add("external");
                return Csv.Parse(File.ReadAllText(file, Encoding.UTF8));
            }
        }
        origins.Add("embedded");
        var assembly = Assembly.GetExecutingAssembly();
        using var stream = assembly.GetManifestResourceStream("data/" + name)
            ?? throw new IOException("Recurso no encontrado: data/" + name);
        using var reader = new StreamReader(stream, Encoding.UTF8);
        return Csv.Parse(reader.ReadToEnd());
    }

    private static Dictionary<string, int> Header(List<string> row)
    {
        var h = new Dictionary<string, int>(StringComparer.OrdinalIgnoreCase);
        for (var i = 0; i < row.Count; i++)
            h[row[i].Trim().ToLowerInvariant()] = i;
        return h;
    }

    private static string Get(List<string> row, Dictionary<string, int> header, string key)
    {
        if (!header.TryGetValue(key, out var index)) return "";
        if (index < 0 || index >= row.Count) return "";
        return (row[index] ?? "").Trim();
    }

    private static string? ResolveDataDir(string? explicitDir)
    {
        if (!string.IsNullOrWhiteSpace(explicitDir))
        {
            var p = Path.GetFullPath(explicitDir);
            if (File.Exists(Path.Combine(p, "contacts.csv"))) return p;
            throw new IOException("Directorio de datos no válido: " + p);
        }
        var env = Environment.GetEnvironmentVariable("PROSEGUR_DATA");
        if (!string.IsNullOrWhiteSpace(env))
        {
            var p = Path.GetFullPath(env);
            if (File.Exists(Path.Combine(p, "contacts.csv"))) return p;
        }

        var candidates = new List<string>();
        var cwd = Directory.GetCurrentDirectory();
        candidates.Add(Path.Combine(cwd, "data"));
        candidates.Add(cwd);

        try
        {
            var dir = AppContext.BaseDirectory;
            for (var i = 0; i < 5 && !string.IsNullOrEmpty(dir); i++)
            {
                candidates.Add(Path.Combine(dir, "data"));
                candidates.Add(dir);
                dir = Path.GetDirectoryName(dir.TrimEnd(Path.DirectorySeparatorChar,
                    Path.AltDirectorySeparatorChar));
            }
        }
        catch
        {
            // Embedded data is still available.
        }

        foreach (var candidate in candidates)
        {
            if (!string.IsNullOrEmpty(candidate) && File.Exists(Path.Combine(candidate, "contacts.csv")))
                return candidate;
        }
        return null;
    }
}
