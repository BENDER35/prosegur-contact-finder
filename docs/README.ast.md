# Prosegur Contact Finder

Buscador de datos de contautu y persones de referencia de Prosegur, ensin dependencies esternes y con dos implementaciones equivalentes:

- **Windows:** aplicación de consola .NET, autosuficiente y d'un solu ficheru (`.exe`).
- **Linux/macOS:** aplicación de consola Java, distribuyida como JAR executable.

Los datos vienen de páxines oficiales y públiques de Prosegur. L'aplicación funciona ensin conexón: el conxuntu de datos va incluyíu nos dos executables. El comandu opcional `check-sources` comprueba que les URLs de les fontes siguen respondiendo.

> Documentación: [Español](../README.md) · [English](README.en.md) · [Euskara](README.eu.md) · **Asturianu**

## Conteníu

- 72 contactos d'organizaciones, oficines y canales d'atención.
- 24 persones de referencia (consejos d'alministración, direición y contactos públicos).
- 32 fontes oficiales documentaes.
- 17 países/ámbitos, incluyíos los contactos corporativos globales.
- Búsqueda ensin tildes nin mayúscules, filtros, salida en tabla, JSON y CSV.
- Interfaz en castellanu, inglés, vascu y asturianu.

## Entamu rápidu

### Windows

Descarga el ZIP de la última release, descomprímelu y executa dende PowerShell o CMD:

```powershell
.\prosegur-contact-finder.exe --help
.\prosegur-contact-finder.exe search "Christian Gut"
.\prosegur-contact-finder.exe contacts --country ES
```

Nun fai falta instalar .NET. Si quies usar los tos propios datos, pon una carpeta `data` xunto al `.exe` o indica la ruta con `--data`.

### Linux/macOS

Necesita **Java 17 o superior**. Dende'l ZIP de la release:

```bash
cd prosegur-contact-finder-1.0.1/linux
./prosegur-contact-finder --help
./prosegur-contact-finder search "Christian Gut"
./prosegur-contact-finder contacts --country ES
```

Tamién pues executar el JAR directamente:

```bash
java -jar prosegur-contact-finder.jar search "Madrid" --country ES
```

### Dende'l repositoriu

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help

scripts/build-dotnet.sh   # necesita SDK de .NET 8+
```

## Comandos

| Comandu | Descripción |
|---|---|
| `search <términu...>` | Busca en contactos y persones. Toos los términos tienen d'apaecer. |
| `list` | Llista tolos rexistros. |
| `contacts` | Llista o busca solo contactos. |
| `people` | Llista o busca solo persones de referencia. |
| `sources` | Amuesa les fontes oficiales documentaes. |
| `check-sources` | Comprueba per rede que les URLs de les fontes respuenden. |
| `stats` | Estadístiques del conxuntu de datos. |
| `version` | Amuesa la versión. |
| `help` | Amuesa l'ayuda. |

## Opciones

| Opción | Valores | Descripción |
|---|---|---|
| `--country <códigu>` | `ES`, `MX`, `US`, `global`… | Filtra per códigu o nome de país. |
| `--category <categoría>` | `office`, `customer_service`, `security`, `cash`, `alarms`, `investor_relations`… | Filtra contactos per categoría. |
| `--area <área>` | `board`, `executive`, `management`, `contact` | Filtra persones per área. |
| `--type <tipu>` | `all`, `contacts`, `people` | Restrinxe'l tipu de resultáu. |
| `--limit <n>` | númberu; `0` = toos | Máximu de resultaos (50 por defeutu). |
| `--format <formatu>` | `table`, `json`, `csv` | Formatu de salida. |
| `--lang <llingua>` | `es`, `en`, `eu`, `ast` | Llingua de la interfaz. |
| `--data <direutoriu>` | ruta | Direutoriu alternativu colos CSV. |
| `--timeout <segundos>` | númberu | Tiempu máximu por fonte en `check-sources` (20 por defeutu). |
| `--help`, `-h` | | Amuesa l'ayuda. |
| `--version`, `-V` | | Amuesa la versión. |

Les opciones almiten `--opcion valor` y `--opcion=valor`.

## Exemplos

```bash
# Buscar una persona pol nome
prosegur-contact-finder search "Christian Gut"

# Oficines n'España
prosegur-contact-finder search Madrid --type contacts --country ES

# Conseyeros en JSON
prosegur-contact-finder people --area board --format json

# Contactos de México en CSV
prosegur-contact-finder contacts --country MX --format csv

# Fontes y comprobación
prosegur-contact-finder sources
prosegur-contact-finder check-sources

# Estadístiques
prosegur-contact-finder stats --format json

# Interfaz n'asturianu
prosegur-contact-finder --lang ast --help
```

## Formatos de salida

- **table** (por defeutu): tabla lleíble pa terminal; les columnes llargues trúnquense.
- **json**: `query`, `count`, `data_origin` y `results` nes búsquedes; oxetos/arrays específicos en `stats` y `sources`.
- **csv**: cabecera y campos ente comines según RFC 4180 cuando fai falta. Afayadizu pa fueyes de cálculu.

## Datos

Los ficheros tán en `data/`:

| Ficheru | Campos principales |
|---|---|
| `contacts.csv` | `id`, `country_code`, `country`, `organization`, `category`, `name`, `service`, `phone`, `email`, `address`, `city`, `website`, `source_url`, `notes` |
| `people.csv` | `id`, `name`, `role`, `organization`, `country_code`, `country`, `area`, `email`, `phone`, `address`, `website`, `source_url`, `bio`, `notes` |
| `sources.csv` | `id`, `title`, `url`, `type`, `last_checked`, `notes` |

### Prioridá de carga

1. `--data <direutoriu>` (si contién `contacts.csv`).
2. Variable d'entornu `PROSEGUR_DATA`.
3. Carpeta `data/` xunto al executable o en direutorios superiores.
4. Datos integraos dientro del executable/JAR.

Pues actualizar los CSV ensin recompilar: pon la to carpeta `data` xunto al binariu.

### Actualizar los datos

1. Edita los CSV calteniendo la cabecera y los identificadores únicos.
2. Verifica cada datu na URL indicada en `source_url`.
3. Actualiza `last_checked` en `sources.csv`.
4. Executa `check-sources` pa detectar enllaces cayíos.
5. Recompila si quies que los datos queden integraos nos binarios.

Usa namás información publicada oficialmente. Nun amiestes datos personales privaos, teléfonos particulares nin correos non publicaos pola empresa.

## Comprobar fontes

```bash
prosegur-contact-finder check-sources --timeout 15
```

El comandu fai peticiones HTTP GET en paralelu y amuesa `[OK (200)]` o l'error correspondiente. Necesita conexón a internet; el restu de comandos funcionen ensin rede.

## Compilar y probar

Requisitos: JDK 17+ pa Java y SDK de .NET 8+ pa Windows. Probáu con Java 25 y .NET 10; nun fai falta Maven.

```bash
scripts/build-all.sh          # Java + Windows
scripts/test.sh               # pruebas funcionales (ensin rede)
scripts/test.sh --network     # inclúi check-sources
scripts/package-release.sh    # ZIP en dist/release/
```

El fluxu de .NET xenera un executable autosuficiente `win-x64`. Pa otra arquitectura:

```bash
RID=win-arm64 scripts/build-dotnet.sh
```

## Estructura del proyectu

```
.
├── data/                  # CSV de contactos, persones y fontes
├── dotnet/                # implementación .NET (Windows)
├── java/                  # implementación Java (Linux/macOS)
├── linux/                 # llanzador de shell pal JAR
├── scripts/               # compilación, pruebas y empaquetáu
├── docs/                  # README y guíes didáutiques en 4 llingües
└── .github/               # workflow d'espeyu GitHub → GitLab
```

## Guía didáutica

La [guía didáutica n'asturianu](GUIA_DIDACTICA.ast.md) esplica paso a pasu cómo instalar, usar, interpretar la salida, caltener los datos y resolver problemes. Tamién ta disponible en [castellanu](GUIA_DIDACTICA.md), [inglés](GUIA_DIDACTICA.en.md) y [vascu](GUIA_DIDACTICA.eu.md).

## Repositorios y espeyu

- GitHub: <https://github.com/BENDER35/prosegur-contact-finder>
- GitLab: <https://gitlab.com/BENDER_5000/prosegur-contact-finder>

Los dos repositorios sincronícense automáticamente nes dos direiciones: GitHub Actions unvia los cambeos de GitHub a GitLab y revisa GitLab cada 5 minutos pa traer los cambeos contrarios; amás, l'espeyu de push nativu de GitLab replica en GitHub los cambeos fechos en GitLab. Los conflictos de fusión detienen el procesu pa resolvelos a mano.

## Avisu

Esti proyectu nun ta afiliáu oficialmente a Prosegur. Los datos recóllense de páxines públiques y pueden cambiar. Verifica siempre la información na fonte orixinal enantes d'usala. Respeta la llexislación de proteición de datos y usa los contactos namás pa fines llexítimos.

## Llicencia

MIT. Consulta [LICENSE](../LICENSE).
