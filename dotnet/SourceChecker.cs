namespace ProsegurContactFinder;

/// <summary>Best-effort reachability check for the public source URLs.</summary>
public static class SourceChecker
{
    public static List<Models.CheckResult> Check(IReadOnlyList<Models.Source> sources, int timeoutSeconds)
    {
        var timeout = Math.Max(1, timeoutSeconds);
        using var client = new HttpClient
        {
            Timeout = TimeSpan.FromSeconds(timeout)
        };
        client.DefaultRequestHeaders.UserAgent.ParseAdd(
            "Mozilla/5.0 (compatible; ProsegurContactFinder/1.0; +https://github.com/BENDER35/prosegur-contact-finder)");
        client.DefaultRequestHeaders.Accept.ParseAdd(
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8");

        var tasks = sources.Select(s => CheckOne(client, s, timeout)).ToArray();
        try
        {
            Task.WaitAll(tasks);
        }
        catch (AggregateException)
        {
            // Individual failures are handled inside CheckOne.
        }
        return tasks.Select(t => t.IsCompletedSuccessfully
            ? t.Result
            : new Models.CheckResult("", "", "", false, -1, "Task failed")).ToList();
    }

    private static async Task<Models.CheckResult> CheckOne(HttpClient client, Models.Source source,
        int timeout)
    {
        try
        {
            using var request = new HttpRequestMessage(HttpMethod.Get, source.Url);
            using var cts = new CancellationTokenSource(TimeSpan.FromSeconds(timeout));
            using var response = await client.SendAsync(request,
                HttpCompletionOption.ResponseHeadersRead, cts.Token);
            var code = (int)response.StatusCode;
            var ok = code >= 200 && code < 400;
            return new Models.CheckResult(source.Id, source.Title, source.Url, ok, code,
                ok ? "" : "HTTP " + code);
        }
        catch (Exception e)
        {
            var message = e.GetType().Name;
            if (!string.IsNullOrWhiteSpace(e.Message))
                message += ": " + e.Message.Replace('\n', ' ');
            if (message.Length > 160) message = message[..157] + "...";
            return new Models.CheckResult(source.Id, source.Title, source.Url, false, -1, message);
        }
    }
}
