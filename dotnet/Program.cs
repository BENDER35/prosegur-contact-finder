using System.Text;

namespace ProsegurContactFinder;

/// <summary>Command-line entry point.</summary>
public static class Program
{
    private static readonly HashSet<string> Commands = new(StringComparer.Ordinal)
    {
        "search", "list", "contacts", "people", "sources", "check-sources",
        "stats", "version", "help"
    };

    public static int Main(string[] args)
    {
        Console.OutputEncoding = Encoding.UTF8;
        return Run(args);
    }

    private static int Run(string[] args)
    {
        var lang = PreScanLang(args);
        var i18n = new I18n(lang);
        if (!I18n.IsValid(lang))
        {
            Console.Error.WriteLine(i18n.T("err.invalid_lang", lang));
            return 1;
        }

        Options options;
        try
        {
            options = Parse(args);
        }
        catch (UsageException e)
        {
            Console.Error.WriteLine(i18n.T(e.Key, e.Args));
            Console.Error.WriteLine(i18n.T("err.hint"));
            return 1;
        }

        if (options.Help)
        {
            Output.PrintHelp(i18n);
            return 0;
        }
        if (options.Version || options.Command == "version")
        {
            Output.PrintVersion(i18n);
            return 0;
        }
        if (options.Command == "help")
        {
            Output.PrintHelp(i18n);
            return 0;
        }

        DataStore store;
        try
        {
            store = DataStore.Load(options.Data);
        }
        catch (Exception e)
        {
            Console.Error.WriteLine(i18n.T("err.data_not_found", e.Message));
            Console.Error.WriteLine(i18n.T("msg.data_hint"));
            return 2;
        }

        try
        {
            switch (options.Command)
            {
                case "sources":
                    Output.PrintSources(store.Sources, options.Format, i18n);
                    break;
                case "stats":
                    Output.PrintStats(store.Dataset(), options.Format, i18n);
                    break;
                case "check-sources":
                {
                    var results = SourceChecker.Check(store.Sources, options.Timeout);
                    Output.PrintCheckResults(results, i18n);
                    break;
                }
                default:
                {
                    var type = options.Command switch
                    {
                        "contacts" => "contacts",
                        "people" => "people",
                        _ => options.Type
                    };
                    var query = string.Join(" ", options.Terms).Trim();
                    var hits = store.Search(query, options.Country, options.Category,
                        options.Area, type, options.Limit);
                    var total = store.TotalMatches(query, options.Country, options.Category,
                        options.Area, type);
                    Output.PrintHits(hits, query, total, options.Limit, options.Format, i18n,
                        store.Origin);
                    break;
                }
            }
        }
        catch (Exception e)
        {
            Console.Error.WriteLine(i18n.T("err.load", "datos", e.Message));
            return 2;
        }
        return 0;
    }

    private static string PreScanLang(string[] args)
    {
        var lang = I18n.Detect();
        for (var i = 0; i < args.Length; i++)
        {
            if (args[i].StartsWith("--lang=", StringComparison.Ordinal))
                lang = args[i]["--lang=".Length..];
            else if (args[i] == "--lang" && i + 1 < args.Length)
                lang = args[i + 1];
        }
        return lang;
    }

    private static Options Parse(string[] args)
    {
        var o = new Options();
        for (var i = 0; i < args.Length; i++)
        {
            var arg = args[i];
            if (arg is "--help" or "-h")
            {
                o.Help = true;
                continue;
            }
            if (arg is "--version" or "-V")
            {
                o.Version = true;
                continue;
            }
            if (arg.StartsWith("--", StringComparison.Ordinal))
            {
                string key;
                string value;
                var eq = arg.IndexOf('=');
                if (eq >= 0)
                {
                    key = arg[..eq];
                    value = arg[(eq + 1)..];
                }
                else
                {
                    key = arg;
                    if (i + 1 >= args.Length) throw new UsageException("err.missing_value", key);
                    value = args[++i];
                }
                switch (key)
                {
                    case "--country": o.Country = value; break;
                    case "--category": o.Category = value; break;
                    case "--area": o.Area = value; break;
                    case "--type": o.Type = value.ToLowerInvariant(); break;
                    case "--limit": o.Limit = ParseInt(value); break;
                    case "--format": o.Format = value.ToLowerInvariant(); break;
                    case "--lang": o.Lang = value.ToLowerInvariant(); break;
                    case "--data": o.Data = value; break;
                    case "--timeout": o.Timeout = ParseInt(value); break;
                    default: throw new UsageException("err.unknown_option", key);
                }
                continue;
            }
            if (arg.StartsWith('-') && arg.Length > 1)
                throw new UsageException("err.unknown_option", arg);
            if (o.Command is null)
                o.Command = arg.ToLowerInvariant();
            else
                o.Terms.Add(arg);
        }

        o.Command ??= "help";
        if (o.Command == "check") o.Command = "check-sources";
        if (!Commands.Contains(o.Command))
            throw new UsageException("err.unknown_command", o.Command);
        if (o.Format is not ("table" or "json" or "csv"))
            throw new UsageException("err.invalid_format", o.Format);
        if (o.Type is not ("all" or "contacts" or "people"))
            throw new UsageException("err.invalid_type", o.Type);
        if (o.Lang is not null && !I18n.IsValid(o.Lang))
            throw new UsageException("err.invalid_lang", o.Lang);
        if (o.Limit < 0)
            throw new UsageException("err.invalid_number", o.Limit.ToString());
        if (o.Timeout < 1)
            throw new UsageException("err.invalid_number", o.Timeout.ToString());
        return o;
    }

    private static int ParseInt(string value)
    {
        if (int.TryParse(value, out var result)) return result;
        throw new UsageException("err.invalid_number", value);
    }

    private sealed class Options
    {
        public string? Command;
        public List<string> Terms { get; } = new();
        public string? Country;
        public string? Category;
        public string? Area;
        public string Type = "all";
        public string Format = "table";
        public string? Lang;
        public string? Data;
        public int Limit = 50;
        public int Timeout = 20;
        public bool Help;
        public bool Version;
    }

    private sealed class UsageException : Exception
    {
        public string Key { get; }
        public object[] Args { get; }

        public UsageException(string key, params object[] args) : base(key)
        {
            Key = key;
            Args = args;
        }
    }
}
