namespace ProsegurContactFinder;

public static class Models
{
    public sealed record Contact(
        string Id,
        string CountryCode,
        string Country,
        string Organization,
        string Category,
        string Name,
        string Service,
        string Phone,
        string Email,
        string Address,
        string City,
        string Website,
        string SourceUrl,
        string Notes);

    public sealed record Person(
        string Id,
        string Name,
        string Role,
        string Organization,
        string CountryCode,
        string Country,
        string Area,
        string Email,
        string Phone,
        string Address,
        string Website,
        string SourceUrl,
        string Bio,
        string Notes);

    public sealed record Source(
        string Id,
        string Title,
        string Url,
        string Type,
        string LastChecked,
        string Notes);

    public sealed record Hit(
        string Type,
        string Id,
        string Name,
        string Role,
        string Organization,
        string CountryCode,
        string Country,
        string Category,
        string Phone,
        string Email,
        string Address,
        string City,
        string Website,
        string SourceUrl,
        string Notes,
        string Bio);

    public sealed record CheckResult(
        string SourceId,
        string Title,
        string Url,
        bool Ok,
        int Status,
        string Error);

    public sealed record Dataset(
        List<Contact> Contacts,
        List<Person> People,
        List<Source> Sources,
        string Origin);
}
