# Prosegur Contact Finder

Buscador de datos de contacto y personas de referencia de Prosegur, sin dependencias externas y con dos implementaciones equivalentes:

- **Windows:** aplicación de consola .NET, autocontenida y de un solo archivo (`.exe`).
- **Linux/macOS:** aplicación de consola Java, distribuida como JAR ejecutable.

Los datos proceden de páginas oficiales y públicas de Prosegur. La aplicación funciona sin conexión: el conjunto de datos va incluido en ambos ejecutables. El comando `check-sources` permite comprobar, de forma opcional, que las URLs de las fuentes siguen respondiendo.

> Documentación disponible en: **Español** · [English](docs/README.en.md) · [Euskara](docs/README.eu.md) · [Asturianu](docs/README.ast.md)

## Contenido

- 72 contactos de organizaciones, oficinas y canales de atención.
- 24 personas de referencia (consejos de administración, dirección y contactos públicos).
- 32 fuentes oficiales documentadas.
- 17 países/ámbitos, incluidos los contactos corporativos globales.
- Búsqueda sin tildes ni mayúsculas, filtros, salida en tabla, JSON y CSV.
- Interfaz en español, inglés, euskera y asturiano.

## Inicio rápido

### Windows

Descarga el ZIP de la última release, descomprímelo y ejecuta desde PowerShell o CMD:

```powershell
.\prosegur-contact-finder.exe --help
.\prosegur-contact-finder.exe search "Christian Gut"
.\prosegur-contact-finder.exe contacts --country ES
```

No hace falta instalar .NET. Si quieres usar tus propios datos, coloca una carpeta `data` junto al `.exe` o indica la ruta con `--data`.

### Linux/macOS

Requiere **Java 17 o superior**. Con el ZIP de la release:

```bash
cd prosegur-contact-finder-1.0.1/linux
./prosegur-contact-finder --help
./prosegur-contact-finder search "Christian Gut"
./prosegur-contact-finder contacts --country ES
```

También puedes ejecutar el JAR directamente:

```bash
java -jar prosegur-contact-finder.jar search "Madrid" --country ES
```

### Desde el repositorio

```bash
# Java
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help

# .NET para Windows (requiere SDK de .NET 8+)
scripts/build-dotnet.sh
```

## Comandos

| Comando | Descripción |
|---|---|
| `search <término...>` | Busca en contactos y personas. Todos los términos deben aparecer. |
| `list` | Lista todos los registros. |
| `contacts` | Lista o busca solo contactos. |
| `people` | Lista o busca solo personas de referencia. |
| `sources` | Muestra las fuentes oficiales documentadas. |
| `check-sources` | Comprueba por red que las URLs de las fuentes responden. |
| `stats` | Estadísticas del conjunto de datos. |
| `version` | Muestra la versión. |
| `help` | Muestra la ayuda. |

## Opciones

| Opción | Valores | Descripción |
|---|---|---|
| `--country <código>` | `ES`, `MX`, `US`, `global`… | Filtra por código o nombre de país. |
| `--category <categoría>` | `office`, `customer_service`, `security`, `cash`, `alarms`, `investor_relations`… | Filtra contactos por categoría. |
| `--area <área>` | `board`, `executive`, `management`, `contact` | Filtra personas por área. |
| `--type <tipo>` | `all`, `contacts`, `people` | Restringe el tipo de resultado. |
| `--limit <n>` | número; `0` = todos | Máximo de resultados (50 por defecto). |
| `--format <formato>` | `table`, `json`, `csv` | Formato de salida. |
| `--lang <idioma>` | `es`, `en`, `eu`, `ast` | Idioma de la interfaz. |
| `--data <directorio>` | ruta | Directorio alternativo con los CSV. |
| `--timeout <segundos>` | número | Tiempo máximo por fuente en `check-sources` (20 por defecto). |
| `--help`, `-h` | | Muestra la ayuda. |
| `--version`, `-V` | | Muestra la versión. |

Las opciones admiten tanto `--opcion valor` como `--opcion=valor`.

## Ejemplos

```bash
# Buscar una persona por nombre
prosegur-contact-finder search "Christian Gut"

# Buscar oficinas en España
prosegur-contact-finder search Madrid --type contacts --country ES

# Consejeros en JSON
prosegur-contact-finder people --area board --format json

# Contactos de México en CSV
prosegur-contact-finder contacts --country MX --format csv

# Ver las fuentes y comprobar que responden
prosegur-contact-finder sources
prosegur-contact-finder check-sources

# Estadísticas
prosegur-contact-finder stats --format json

# Interfaz en euskera
prosegur-contact-finder --lang eu --help
```

## Formatos de salida

- **table** (por defecto): tabla legible para terminal. Trunca las columnas largas.
- **json**: objeto con `query`, `count`, `data_origin` y `results` (o el objeto/array correspondiente en `stats` y `sources`).
- **csv**: cabecera y campos entrecomillados según RFC 4180 cuando es necesario. Ideal para hojas de cálculo.

## Datos

Los archivos están en `data/`:

| Archivo | Campos principales |
|---|---|
| `contacts.csv` | `id`, `country_code`, `country`, `organization`, `category`, `name`, `service`, `phone`, `email`, `address`, `city`, `website`, `source_url`, `notes` |
| `people.csv` | `id`, `name`, `role`, `organization`, `country_code`, `country`, `area`, `email`, `phone`, `address`, `website`, `source_url`, `bio`, `notes` |
| `sources.csv` | `id`, `title`, `url`, `type`, `last_checked`, `notes` |

### Prioridad de carga

1. `--data <directorio>` (si contiene `contacts.csv`).
2. Variable de entorno `PROSEGUR_DATA`.
3. Carpeta `data/` junto al ejecutable o en directorios superiores.
4. Datos integrados dentro del ejecutable/JAR.

Así puedes actualizar los CSV sin recompilar: coloca tu carpeta `data` junto al binario.

### Actualizar los datos

1. Edita los CSV manteniendo la cabecera y los identificadores únicos.
2. Verifica cada dato en la URL indicada en `source_url`.
3. Actualiza `last_checked` en `sources.csv`.
4. Ejecuta `check-sources` para detectar enlaces caídos.
5. Recompila si quieres que los datos queden integrados en los binarios.

Usa únicamente información publicada oficialmente. No añadas datos personales privados, teléfonos particulares ni correos no publicados por la empresa.

## Comprobar fuentes

```bash
prosegur-contact-finder check-sources --timeout 15
```

El comando hace peticiones HTTP GET en paralelo y muestra `[OK (200)]` o el error correspondiente. Requiere conexión a internet; el resto de comandos funcionan sin red.

## Compilar y probar

Requisitos: JDK 17+ para Java y SDK de .NET 8+ para Windows. Los scripts se han probado con Java 25, .NET 10 y Maven no es necesario.

```bash
scripts/build-all.sh          # Java + Windows
scripts/test.sh               # pruebas funcionales (sin red)
scripts/test.sh --network     # incluye check-sources
scripts/package-release.sh    # ZIP en dist/release/
```

El flujo de compilación de .NET genera un ejecutable autocontenido `win-x64`. Para otra arquitectura:

```bash
RID=win-arm64 scripts/build-dotnet.sh
```

## Estructura del proyecto

```
.
├── data/                  # CSV de contactos, personas y fuentes
├── dotnet/                # implementación .NET (Windows)
├── java/                  # implementación Java (Linux/macOS)
├── linux/                 # lanzador de shell para el JAR
├── scripts/               # compilación, pruebas y empaquetado
├── docs/                  # README y guía didáctica en 4 idiomas
└── .github/               # workflow de espejo GitHub → GitLab
```

## Guía didáctica

La [guía didáctica en español](docs/GUIA_DIDACTICA.md) explica paso a paso cómo instalar, usar, interpretar la salida, mantener los datos y resolver problemas. También está disponible en [inglés](docs/GUIA_DIDACTICA.en.md), [euskera](docs/GUIA_DIDACTICA.eu.md) y [asturiano](docs/GUIA_DIDACTICA.ast.md).

## Repositorios y espejo

- GitHub: <https://github.com/BENDER35/prosegur-contact-finder>
- GitLab: <https://gitlab.com/BENDER_5000/prosegur-contact-finder>

Ambos repositorios se sincronizan automáticamente en las dos direcciones: GitHub Actions envía los cambios de GitHub a GitLab y revisa GitLab cada 5 minutos para traer los cambios contrarios; además, el espejo de push nativo de GitLab replica en GitHub los cambios hechos en GitLab. Los conflictos de fusión detienen el proceso para resolverlos a mano.

## Aviso

Este proyecto no está afiliado oficialmente a Prosegur. Los datos se recopilan de páginas públicas y pueden cambiar. Verifica siempre la información en la fuente original antes de usarla. Respeta la legislación de protección de datos y utiliza los contactos únicamente para fines legítimos.

## Licencia

MIT. Consulta [LICENSE](LICENSE).

<!-- PLATAFORMAS:INICIO -->
## Plataformas: Windows · Android (APK) · Termux y espejo GitHub <-> GitLab

| Plataforma | Versión en este repo | Uso |
|---|---|---|
| Linux | Programa principal del repo (`dotnet/ProsegurContactFinder.csproj`) | Ejecuta el programa como indica el README principal |
| Windows | `windows/prosegur-contact-finder.cmd` / `windows/prosegur-contact-finder.ps1`, o el proyecto .NET: `dotnet/ProsegurContactFinder.csproj` | `powershell -ExecutionPolicy Bypass -File windows\prosegur-contact-finder.ps1 --list` · `windows\prosegur-contact-finder.cmd` |
| Android (APK) | `android/prosegur-contact-finder.apk` (WebView + puente a Termux) | Instala el APK y pulsa «Ejecutar en Termux» (requiere Termux de F-Droid) |
| Termux | `termux/prosegur-contact-finder.sh` | `bash termux/prosegur-contact-finder.sh --install` · `bash termux/prosegur-contact-finder.sh --list` · `bash termux/prosegur-contact-finder.sh --run 1` |

- **Espejo bidireccional automático:** GitHub: https://github.com/BENDER35/prosegur-contact-finder · GitLab: https://gitlab.com/BENDER_5000/prosegur-contact-finder
- GitLab → GitHub: *push mirror* nativo de GitLab (Settings → Repository → Mirroring) + respaldo `mirror-pull-gitlab.yml`.
- GitHub → GitLab: workflow `mirror-to-gitlab.yml` + `scripts/mirror.sh --to gitlab` (sin `--force`; si diverge, avisa).
- Verificar sin escribir: `bash scripts/mirror.sh --to gitlab --verify` y `bash scripts/mirror.sh --to github --verify`.
- Detalle completo y comandos de compilación: [`PLATAFORMAS.md`](PLATAFORMAS.md).
<!-- PLATAFORMAS:FIN -->
