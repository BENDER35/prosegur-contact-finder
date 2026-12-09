using System.Text;

namespace ProsegurContactFinder;

/// <summary>Minimal RFC 4180 CSV reader/writer. No external dependencies.</summary>
public static class Csv
{
    public static List<List<string>> Parse(string text)
    {
        var rows = new List<List<string>>();
        var row = new List<string>();
        var field = new StringBuilder();
        var inQuotes = false;
        var i = 0;
        var n = text.Length;
        if (n > 0 && text[0] == '\uFEFF') i = 1;

        while (i < n)
        {
            var ch = text[i];
            if (inQuotes)
            {
                if (ch == '"')
                {
                    if (i + 1 < n && text[i + 1] == '"')
                    {
                        field.Append('"');
                        i += 2;
                    }
                    else
                    {
                        inQuotes = false;
                        i++;
                    }
                }
                else
                {
                    field.Append(ch);
                    i++;
                }
                continue;
            }

            if (ch == '"')
            {
                inQuotes = true;
                i++;
            }
            else if (ch == ',')
            {
                row.Add(field.ToString());
                field.Clear();
                i++;
            }
            else if (ch == '\r')
            {
                i++;
            }
            else if (ch == '\n')
            {
                row.Add(field.ToString());
                field.Clear();
                if (!IsBlank(row)) rows.Add(row);
                row = new List<string>();
                i++;
            }
            else
            {
                field.Append(ch);
                i++;
            }
        }

        if (field.Length > 0 || row.Count > 0)
        {
            row.Add(field.ToString());
            if (!IsBlank(row)) rows.Add(row);
        }
        return rows;
    }

    private static bool IsBlank(List<string> row)
    {
        foreach (var value in row)
        {
            if (!string.IsNullOrEmpty(value)) return false;
        }
        return true;
    }

    public static string Quote(string? value)
    {
        value ??= "";
        var needsQuote = value.Contains(',') || value.Contains('"')
            || value.Contains('\n') || value.Contains('\r');
        if (!needsQuote) return value;
        return "\"" + value.Replace("\"", "\"\"") + "\"";
    }
}
