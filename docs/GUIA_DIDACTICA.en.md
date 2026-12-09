# Tutorial — Prosegur Contact Finder

This guide explains step by step how to install and use the finder on Windows and Linux/macOS, how to interpret results and how to maintain the dataset. It assumes no previous command-line experience.

> Languages: [Español](GUIA_DIDACTICA.md) · **English** · [Euskara](GUIA_DIDACTICA.eu.md) · [Asturianu](GUIA_DIDACTICA.ast.md)

## 1. What it is and what it is for

Prosegur Contact Finder is a lookup tool that gathers publicly published contact data from Prosegur and its subsidiaries, together with public information about board members and executives (reference people).

It answers questions such as:

- What is Prosegur's investor-relations email?
- Which customer-service phone number is listed in Chile?
- Who chairs the Prosegur Cash board?
- Which offices does Prosegur have in the United States?
- Which official page does each record come from?

The tool does **not** scrape the web in real time: it works with a verified dataset bundled into the program. The `check-sources` command checks that the source URLs are still reachable.

## 2. Requirements

### Windows

- Windows 10 or 11 (64-bit).
- No .NET installation: the `.exe` is self-contained.

### Linux/macOS

- Java 17 or later. Check with:

```bash
java -version
```

If missing, install OpenJDK from your package manager or from <https://adoptium.net>.

## 3. Installation

### 3.1 Windows

1. Download `prosegur-contact-finder-1.0.0.zip` from the releases section.
2. Right-click and choose **Extract All**.
3. Open the `windows` folder.
4. Click the Explorer address bar, type `powershell` and press Enter. You can also open PowerShell and use `cd`.

Verify it works:

```powershell
.\prosegur-contact-finder.exe version
```

> If SmartScreen warns about an unsigned new executable, confirm that you downloaded it from the official repository and choose **More info → Run anyway**.

### 3.2 Linux/macOS

1. Download and extract the ZIP:

```bash
unzip prosegur-contact-finder-1.0.0.zip
cd prosegur-contact-finder-1.0.0/linux
```

2. Make the launcher executable (first time only):

```bash
chmod +x prosegur-contact-finder
```

3. Verify it works:

```bash
./prosegur-contact-finder version
```

## 4. First query

Let us search for Christian Gut Revoredo, who appears on both the Prosegur and Prosegur Cash boards.

**Windows:**

```powershell
.\prosegur-contact-finder.exe search "Christian Gut"
```

**Linux/macOS:**

```bash
./prosegur-contact-finder search "Christian Gut"
```

Approximate output:

```
Datos: externos: .../data
Consulta: Christian Gut
Resultados: 2

Tipo    | Nombre                 | Cargo o servicio               | Organización  | País   | ...
--------+------------------------+--------------------------------+---------------+--------+----
Persona | Christian Gut Revoredo | Consejero Delegado y Consejer… | Prosegur      | Global | ...
Persona | Christian Gut Revoredo | Presidente y Consejero Ejecut… | Prosegur Cash | Global | ...
```

### Reading the output

- **Datos / Data:** whether embedded data or an external folder is in use.
- **Consulta / Query:** the terms you entered.
- **Resultados / Results:** total number of matches.
- **Tipo / Type:** `Contacto` (channel, office, service) or `Persona` (board member, executive, public contact).
- **Fuente / Source:** official URL where the value was verified.

The table truncates long columns with `…` so it fits the terminal. Use JSON or CSV to see every field.

## 5. Multi-term search

Every term must appear somewhere in the record. Matching ignores case and accents.

```bash
./prosegur-contact-finder search "madrid office"
./prosegur-contact-finder search "cash mexico"
./prosegur-contact-finder search "investors"
```

With no matches you will see `No results.` and the program still exits successfully (code 0).

## 6. Filtering

### By country

```bash
./prosegur-contact-finder contacts --country ES
./prosegur-contact-finder contacts --country MX
./prosegur-contact-finder people --country global
```

Both codes (`ES`, `MX`, `US`) and names (`Spain`, `Mexico`, `United States`) work.

### By contact category

```bash
./prosegur-contact-finder contacts --category investor_relations
./prosegur-contact-finder contacts --category office
./prosegur-contact-finder contacts --category cash
```

Common categories: `office`, `customer_service`, `security`, `cash`, `alarms`, `commercial`, `careers`, `investor_relations`, `press`, `ethics`.

### By people area

```bash
./prosegur-contact-finder people --area board
./prosegur-contact-finder people --area executive
```

Areas: `board`, `executive`, `management`, `contact`.

### Limiting results

```bash
./prosegur-contact-finder contacts --country US --limit 5
./prosegur-contact-finder list --limit 0     # all
```

## 7. Output formats

### Table

The default, designed for reading on screen.

### JSON

```bash
./prosegur-contact-finder people --area board --format json
```

Structure:

```json
{
  "query": "",
  "count": 20,
  "data_origin": "embedded",
  "results": [
    {
      "type": "person",
      "id": "p-helena-revoredo",
      "name": "Helena Revoredo Delvecchio",
      "role": "Presidenta y Consejera Dominical",
      "organization": "Prosegur",
      "country_code": "global",
      "country": "Global",
      "phone": "",
      "email": "",
      "source_url": "https://www.prosegur.com/..."
    }
  ]
}
```

JSON is useful for integrating the tool with other programs. Validate it with `python3 -m json.tool` or `jq`.

### CSV

```bash
./prosegur-contact-finder contacts --country MX --format csv > mexico.csv
```

The result opens directly in Excel, LibreOffice or Google Sheets. Fields containing commas or quotes are quoted according to RFC 4180.

## 8. Consulting sources

```bash
./prosegur-contact-finder sources
```

Shows each source's title, URL, type and last-checked date.

To verify that URLs respond (needs internet):

```bash
./prosegur-contact-finder check-sources --timeout 15
```

Example:

```
[OK (200)] Prosegur - Contacto Inversores - https://www.prosegur.com/...
[OK (200)] Prosegur España - Contacto - https://www.prosegur.es/contacto
...
Fuentes verificadas: 29 OK, 2 con error.
```

An error may mean a changed URL, a temporary block or a JavaScript-only site. Open the URL in a browser and update `sources.csv` if needed.

## 9. Statistics

```bash
./prosegur-contact-finder stats
./prosegur-contact-finder stats --format json
```

Shows how many contacts, people and sources exist and how they are distributed by country, category and area. Useful for spotting gaps (for example, countries without a registered office).

## 10. Languages

The interface is available in Spanish (`es`), English (`en`), Basque (`eu`) and Asturian (`ast`):

```bash
./prosegur-contact-finder --lang en --help
./prosegur-contact-finder --lang eu stats
./prosegur-contact-finder --lang ast search Madrid
```

Without `--lang`, the system language is detected; if it is none of the four, Spanish is used. Data (names, roles, addresses) is shown in its original language.

## 11. Using your own data

The program looks for the CSV files in this order:

1. `--data <directory>`
2. `PROSEGUR_DATA` environment variable
3. `data` folder next to the executable
4. Embedded data

Example:

```bash
./prosegur-contact-finder --data ./my-data search "Madrid"
```

```powershell
.\prosegur-contact-finder.exe --data C:\my-data search "Madrid"
```

The folder must contain at least `contacts.csv`. If `people.csv` or `sources.csv` are missing, those sections are empty. Keep the original headers.

## 12. Maintaining the dataset

1. **Locate the value** on the official website (use `source_url`).
2. **Edit the CSV** with a UTF-8-aware editor (VS Code, LibreOffice "Save as CSV").
3. **Do not change existing `id` values:** they identify records.
4. **Add the source** to `sources.csv` if it is new.
5. **Update `last_checked`** with an ISO date (`YYYY-MM-DD`).
6. **Validate** that the number of columns matches the header.
7. **Test** with `scripts/test.sh` when working from the repository.
8. **Rebuild** to embed the changes in the binaries.

### Quality rules

- Only information published officially by the company.
- No home phone numbers, unpublished personal emails or private information.
- One record per channel/office/person.
- ISO dates (`2026-12-09`).
- Short, verifiable notes.

## 13. Building from source

```bash
git clone https://github.com/BENDER35/prosegur-contact-finder.git
cd prosegur-contact-finder

scripts/build-all.sh
scripts/test.sh
```

- Java: `javac` and `jar` (JDK 17+). No Maven or third-party libraries.
- .NET: SDK 8+; produces a self-contained `win-x64` `.exe`.

Java only:

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help
```

## 14. Troubleshooting

| Symptom | Likely cause | Fix |
|---|---|---|
| `java: command not found` | Java not installed | Install JDK 17+ and reopen the terminal |
| `Permission denied` on Linux | Missing execute permission | `chmod +x prosegur-contact-finder` |
| `Data not found` | `--data` points to a folder without `contacts.csv` | Check the path or use embedded data |
| Garbled accents on Windows | Legacy console encoding | Use Windows Terminal or PowerShell 7; the program forces UTF-8 |
| `check-sources` fails for every URL | No network, proxy or server block | Check connectivity and open a URL in a browser |
| Table cuts off text | Intended behaviour | Use `--format json` or `--format csv` |
| Windows SmartScreen | New unsigned executable | Verify the source and choose "Run anyway" |

Exit codes:

- `0`: success (including "no results").
- `1`: usage error (invalid command, option or value).
- `2`: data-loading error.

## 15. Exercises

1. Search every Spanish contact and save them as CSV.
2. Find the Prosegur Cash investor-relations email.
3. List Prosegur board members as JSON and count them.
4. Find the US offices and identify the state of each city.
5. Check the sources and note how many respond correctly.
6. Switch the interface to Basque and explain which messages are translated.
7. Add a new source to `sources.csv`, update `last_checked` and confirm it appears in `sources`.

## 16. Good practice and legal notes

- Always verify a value at the original source before contacting or publishing it.
- Data can become outdated: companies change phone numbers, offices and officers.
- Do not use the contacts for unsolicited bulk mail or unlawful purposes.
- Respect the GDPR and applicable law: legitimate purpose, minimisation and right to erasure.
- This project is not affiliated with Prosegur; it is an independent collection of public information.

## 17. Glossary

- **Contact:** customer-service channel, office or service with contact details.
- **Reference person:** board member, executive or public contact identified by role.
- **Source:** official page a value comes from.
- **Embedded data:** CSV files included inside the `.exe` or `.jar`.
- **External data:** `data` folder the program loads instead of embedded data.
- **RFC 4180:** common CSV format standard.
