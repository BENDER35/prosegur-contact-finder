# Prosegur Contact Finder

A dependency-free search tool for Prosegur contact data and reference people, with two equivalent implementations:

- **Windows:** self-contained, single-file .NET console application (`.exe`).
- **Linux/macOS:** Java console application shipped as a runnable JAR.

All data comes from official, public Prosegur pages. The application works offline: the dataset is embedded in both binaries. The optional `check-sources` command verifies that source URLs still respond.

> Documentation: [Español](../README.md) · **English** · [Euskara](README.eu.md) · [Asturianu](README.ast.md)

## What is included

- 72 organization, office and customer-service contacts.
- 24 reference people (boards of directors, executives and public contacts).
- 32 documented official sources.
- 17 countries/regions, including global corporate contacts.
- Accent- and case-insensitive search, filters, table/JSON/CSV output.
- Interface in Spanish, English, Basque and Asturian.

## Quick start

### Windows

Download the latest release ZIP, extract it and run from PowerShell or CMD:

```powershell
.\prosegur-contact-finder.exe --help
.\prosegur-contact-finder.exe search "Christian Gut"
.\prosegur-contact-finder.exe contacts --country ES
```

No .NET installation is required. To use your own data, place a `data` folder next to the `.exe` or pass `--data`.

### Linux/macOS

Requires **Java 17+**. From the release ZIP:

```bash
cd prosegur-contact-finder-1.0.1/linux
./prosegur-contact-finder --help
./prosegur-contact-finder search "Christian Gut"
./prosegur-contact-finder contacts --country ES
```

You can also run the JAR directly:

```bash
java -jar prosegur-contact-finder.jar search "Madrid" --country ES
```

### From source

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help

scripts/build-dotnet.sh   # requires .NET SDK 8+
```

## Commands

| Command | Description |
|---|---|
| `search <term...>` | Search contacts and people. Every term must match. |
| `list` | List every record. |
| `contacts` | List or search contacts only. |
| `people` | List or search reference people only. |
| `sources` | Show documented official sources. |
| `check-sources` | Check over the network that source URLs respond. |
| `stats` | Dataset statistics. |
| `version` | Show the version. |
| `help` | Show help. |

## Options

| Option | Values | Description |
|---|---|---|
| `--country <code>` | `ES`, `MX`, `US`, `global`… | Filter by country code or name. |
| `--category <name>` | `office`, `customer_service`, `security`, `cash`, `alarms`, `investor_relations`… | Filter contacts by category. |
| `--area <area>` | `board`, `executive`, `management`, `contact` | Filter people by area. |
| `--type <type>` | `all`, `contacts`, `people` | Restrict the result type. |
| `--limit <n>` | number; `0` = all | Maximum results (default 50). |
| `--format <format>` | `table`, `json`, `csv` | Output format. |
| `--lang <language>` | `es`, `en`, `eu`, `ast` | Interface language. |
| `--data <dir>` | path | Alternative directory containing the CSV files. |
| `--timeout <seconds>` | number | Per-source timeout for `check-sources` (default 20). |
| `--help`, `-h` | | Show help. |
| `--version`, `-V` | | Show the version. |

Options accept both `--option value` and `--option=value`.

## Examples

```bash
# Search for a person
prosegur-contact-finder search "Christian Gut"

# Spanish offices
prosegur-contact-finder search Madrid --type contacts --country ES

# Board members as JSON
prosegur-contact-finder people --area board --format json

# Mexican contacts as CSV
prosegur-contact-finder contacts --country MX --format csv

# Sources and reachability
prosegur-contact-finder sources
prosegur-contact-finder check-sources

# Statistics
prosegur-contact-finder stats --format json

# Basque interface
prosegur-contact-finder --lang eu --help
```

## Output formats

- **table** (default): human-readable terminal table, long columns truncated.
- **json**: `query`, `count`, `data_origin` and `results` for searches; dedicated objects/arrays for `stats` and `sources`.
- **csv**: header plus RFC 4180 quoting where needed. Suitable for spreadsheets.

## Data

Files live in `data/`:

| File | Main fields |
|---|---|
| `contacts.csv` | `id`, `country_code`, `country`, `organization`, `category`, `name`, `service`, `phone`, `email`, `address`, `city`, `website`, `source_url`, `notes` |
| `people.csv` | `id`, `name`, `role`, `organization`, `country_code`, `country`, `area`, `email`, `phone`, `address`, `website`, `source_url`, `bio`, `notes` |
| `sources.csv` | `id`, `title`, `url`, `type`, `last_checked`, `notes` |

### Load priority

1. `--data <dir>` (if it contains `contacts.csv`).
2. `PROSEGUR_DATA` environment variable.
3. `data/` next to the executable or in parent directories.
4. Data embedded in the executable/JAR.

You can update the CSV files without recompiling: place your `data` folder next to the binary.

### Updating the data

1. Edit the CSV files, keeping the header and unique IDs.
2. Verify each value on the URL in `source_url`.
3. Update `last_checked` in `sources.csv`.
4. Run `check-sources` to detect dead links.
5. Rebuild if you want the data embedded in the binaries.

Only add information published officially. Do not add private personal data, home phone numbers or unpublished email addresses.

## Checking sources

```bash
prosegur-contact-finder check-sources --timeout 15
```

The command sends parallel HTTP GET requests and prints `[OK (200)]` or the corresponding error. It needs internet access; every other command works offline.

## Build and test

Requirements: JDK 17+ for Java and .NET SDK 8+ for Windows. Tested with Java 25 and .NET 10; Maven is not required.

```bash
scripts/build-all.sh          # Java + Windows
scripts/test.sh               # functional tests (offline)
scripts/test.sh --network     # includes check-sources
scripts/package-release.sh    # ZIP under dist/release/
```

The .NET pipeline produces a self-contained `win-x64` executable. For another architecture:

```bash
RID=win-arm64 scripts/build-dotnet.sh
```

## Project layout

```
.
├── data/                  # contacts, people and sources CSV
├── dotnet/                # .NET implementation (Windows)
├── java/                  # Java implementation (Linux/macOS)
├── linux/                 # shell launcher for the JAR
├── scripts/               # build, test and packaging scripts
├── docs/                  # READMEs and tutorials in 4 languages
└── .github/               # GitHub → GitLab mirror workflow
```

## Tutorial

The [English tutorial](GUIA_DIDACTICA.en.md) walks through installation, usage, output interpretation, data maintenance and troubleshooting. It is also available in [Spanish](GUIA_DIDACTICA.md), [Basque](GUIA_DIDACTICA.eu.md) and [Asturian](GUIA_DIDACTICA.ast.md).

## Repositories and mirroring

- GitHub: <https://github.com/BENDER35/prosegur-contact-finder>
- GitLab: <https://gitlab.com/BENDER_5000/prosegur-contact-finder>

Both repositories are synchronized automatically in both directions: GitHub Actions sends GitHub changes to GitLab and checks GitLab every 5 minutes to bring back changes made there; GitLab's native push mirror also replicates GitLab changes to GitHub. Merge conflicts stop the process so they can be resolved manually.

## Disclaimer

This project is not officially affiliated with Prosegur. Data is collected from public pages and may change. Always verify information at the original source before use. Respect data-protection law and use the contacts only for legitimate purposes.

## License

MIT. See [LICENSE](../LICENSE).
