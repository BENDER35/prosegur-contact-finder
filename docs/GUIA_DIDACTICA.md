# Guía didáctica — Prosegur Contact Finder

Esta guía explica, paso a paso, cómo instalar y utilizar el buscador tanto en Windows como en Linux/macOS, cómo interpretar los resultados y cómo mantener el conjunto de datos. Está pensada para personas sin experiencia previa en herramientas de línea de comandos.

> Idiomas: **Español** · [English](GUIA_DIDACTICA.en.md) · [Euskara](GUIA_DIDACTICA.eu.md) · [Asturianu](GUIA_DIDACTICA.ast.md)

## 1. ¿Qué es y para qué sirve?

Prosegur Contact Finder es una herramienta de consulta que reúne, en un único lugar, datos de contacto publicados por Prosegur y sus filiales, además de información pública sobre consejeros y directivos (personas de referencia).

Permite responder preguntas como:

- ¿Cuál es el correo de relación con inversores de Prosegur?
- ¿Qué teléfono de atención al cliente hay en Chile?
- ¿Quién preside el consejo de Prosegur Cash?
- ¿Qué oficinas tiene Prosegur en Estados Unidos?
- ¿De qué página oficial sale cada dato?

La herramienta **no rastrea la web en tiempo real**: trabaja con un conjunto de datos verificado e incluido en el programa. El comando `check-sources` sirve para comprobar que las URLs de origen siguen activas.

## 2. Requisitos

### Windows

- Windows 10 u 11 (64 bits).
- No requiere instalar .NET: el `.exe` es autocontenido.

### Linux/macOS

- Java 17 o superior. Comprueba con:

```bash
java -version
```

Si no lo tienes, instala OpenJDK desde el gestor de paquetes de tu distribución o desde <https://adoptium.net>.

## 3. Instalación

### 3.1 Windows

1. Descarga `prosegur-contact-finder-1.0.1.zip` desde la sección de releases.
2. Haz clic derecho y elige **Extraer todo**.
3. Abre la carpeta `windows`.
4. Haz clic en la barra de direcciones del Explorador, escribe `powershell` y pulsa Enter. También puedes abrir PowerShell y navegar con `cd`.

Para comprobar que funciona:

```powershell
.\prosegur-contact-finder.exe version
```

> Si Windows muestra un aviso de SmartScreen por ser un ejecutable nuevo, revisa que lo has descargado del repositorio oficial y elige **Más información → Ejecutar de todas formas**.

### 3.2 Linux/macOS

1. Descarga y descomprime el ZIP:

```bash
unzip prosegur-contact-finder-1.0.1.zip
cd prosegur-contact-finder-1.0.1/linux
```

2. Da permisos de ejecución al lanzador (solo la primera vez):

```bash
chmod +x prosegur-contact-finder
```

3. Comprueba que funciona:

```bash
./prosegur-contact-finder version
```

## 4. Primera consulta

Vamos a buscar a Christian Gut Revoredo, que aparece en los consejos de Prosegur y Prosegur Cash.

**Windows:**

```powershell
.\prosegur-contact-finder.exe search "Christian Gut"
```

**Linux/macOS:**

```bash
./prosegur-contact-finder search "Christian Gut"
```

Resultado aproximado:

```
Datos: externos: .../data
Consulta: Christian Gut
Resultados: 2

Tipo    | Nombre                 | Cargo o servicio               | Organización  | País   | ...
--------+------------------------+--------------------------------+---------------+--------+----
Persona | Christian Gut Revoredo | Consejero Delegado y Consejer… | Prosegur      | Global | ...
Persona | Christian Gut Revoredo | Presidente y Consejero Ejecut… | Prosegur Cash | Global | ...
```

### Cómo leer la salida

- **Datos:** indica si se están usando los datos integrados o una carpeta externa.
- **Consulta:** los términos introducidos.
- **Resultados:** número total de coincidencias.
- **Tipo:** `Contacto` (canal, oficina, servicio) o `Persona` (consejero, directivo, contacto público).
- **Fuente:** URL oficial donde se verificó el dato.

La tabla trunca las columnas largas con `…` para que quepa en la terminal. Para ver todos los campos usa JSON o CSV.

## 5. Buscar con varios términos

Todos los términos deben aparecer en el registro, en cualquier campo. No distingue mayúsculas ni tildes.

```bash
./prosegur-contact-finder search "madrid oficina"
./prosegur-contact-finder search "cash mexico"
./prosegur-contact-finder search "accionistas"
```

Si no hay coincidencias verás `Sin resultados.` y el programa termina correctamente (código 0).

## 6. Filtrar

### Por país

```bash
./prosegur-contact-finder contacts --country ES
./prosegur-contact-finder contacts --country MX
./prosegur-contact-finder people --country global
```

Se acepta el código (`ES`, `MX`, `US`) o el nombre (`España`, `México`, `Estados Unidos`).

### Por categoría de contacto

```bash
./prosegur-contact-finder contacts --category investor_relations
./prosegur-contact-finder contacts --category office
./prosegur-contact-finder contacts --category cash
```

Categorías habituales: `office`, `customer_service`, `security`, `cash`, `alarms`, `commercial`, `careers`, `investor_relations`, `press`, `ethics`.

### Por área de personas

```bash
./prosegur-contact-finder people --area board
./prosegur-contact-finder people --area executive
```

Áreas: `board` (consejo), `executive` (dirección), `management` (gerencia), `contact` (contacto público).

### Limitar resultados

```bash
./prosegur-contact-finder contacts --country US --limit 5
./prosegur-contact-finder list --limit 0     # todos
```

## 7. Formatos de salida

### Tabla

Es el formato por defecto, pensado para leer en pantalla.

### JSON

```bash
./prosegur-contact-finder people --area board --format json
```

Estructura:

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

JSON es útil para integrar la herramienta con otros programas. Puedes validarlo con `python3 -m json.tool` o `jq`.

### CSV

```bash
./prosegur-contact-finder contacts --country MX --format csv > mexico.csv
```

El archivo resultante se abre directamente en Excel, LibreOffice o Google Sheets. Los campos con comas o comillas se entrecomillan según el estándar RFC 4180.

## 8. Consultar las fuentes

```bash
./prosegur-contact-finder sources
```

Muestra el título, la URL, el tipo y la fecha de última comprobación de cada fuente.

Para verificar que las URLs responden (requiere internet):

```bash
./prosegur-contact-finder check-sources --timeout 15
```

Ejemplo de salida:

```
[OK (200)] Prosegur - Contacto Inversores - https://www.prosegur.com/...
[OK (200)] Prosegur España - Contacto - https://www.prosegur.es/contacto
...
Fuentes verificadas: 29 OK, 2 con error.
```

Un error puede deberse a un cambio de URL, a un bloqueo temporal o a que la web exige JavaScript. En ese caso, abre la URL en el navegador y actualiza `sources.csv` si es necesario.

## 9. Estadísticas

```bash
./prosegur-contact-finder stats
./prosegur-contact-finder stats --format json
```

Muestra cuántos contactos, personas y fuentes hay, y su distribución por país, categoría y área. Es útil para detectar huecos (por ejemplo, países sin oficina registrada).

## 10. Idiomas

La interfaz está disponible en español (`es`), inglés (`en`), euskera (`eu`) y asturiano (`ast`):

```bash
./prosegur-contact-finder --lang en --help
./prosegur-contact-finder --lang eu stats
./prosegur-contact-finder --lang ast search Madrid
```

Sin `--lang`, se detecta el idioma del sistema; si no coincide con ninguno de los cuatro, se usa español. Los datos (nombres, cargos, direcciones) se muestran en su idioma original.

## 11. Usar datos propios

El programa busca los CSV en este orden:

1. `--data <directorio>`
2. Variable `PROSEGUR_DATA`
3. Carpeta `data` junto al ejecutable
4. Datos integrados

Ejemplo:

```bash
./prosegur-contact-finder --data ./mis-datos search "Madrid"
```

```powershell
.\prosegur-contact-finder.exe --data C:\mis-datos search "Madrid"
```

La carpeta debe contener al menos `contacts.csv`. Si faltan `people.csv` o `sources.csv`, esas secciones quedarán vacías. Mantén las cabeceras originales.

## 12. Mantener el conjunto de datos

1. **Localiza el dato** en la web oficial (usa `source_url`).
2. **Edita el CSV** con un editor que respete UTF-8 (VS Code, LibreOffice con «Guardar como CSV»).
3. **No cambies los `id`** existentes: se usan para identificar registros.
4. **Añade la fuente** en `sources.csv` si es nueva.
5. **Actualiza `last_checked`** con la fecha (`AAAA-MM-DD`).
6. **Valida** que el número de columnas coincide con la cabecera.
7. **Prueba** con `scripts/test.sh` si trabajas desde el repositorio.
8. **Recompila** para integrar los cambios en los binarios.

### Reglas de calidad

- Solo datos publicados oficialmente por la empresa.
- Nada de teléfonos particulares, correos personales no publicados ni información privada.
- Un registro por canal/oficina/persona.
- Fechas en formato ISO (`2026-12-09`).
- Notas breves y verificables.

## 13. Compilar desde el código

```bash
git clone https://github.com/BENDER35/prosegur-contact-finder.git
cd prosegur-contact-finder

scripts/build-all.sh
scripts/test.sh
```

- Java: `javac` y `jar` (JDK 17+). No usa Maven ni librerías externas.
- .NET: SDK 8+; genera un `.exe` autocontenido para `win-x64`.

Si solo quieres el JAR:

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help
```

## 14. Resolución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `java: command not found` | Java no instalado | Instala JDK 17+ y vuelve a abrir la terminal |
| `Permission denied` en Linux | Falta permiso de ejecución | `chmod +x prosegur-contact-finder` |
| `Data not found` | `--data` apunta a una carpeta sin `contacts.csv` | Revisa la ruta o usa los datos integrados |
| Acentos raros en Windows | Consola con codificación antigua | Usa Windows Terminal o PowerShell 7; el programa fuerza UTF-8 |
| `check-sources` falla en todas | Sin red, proxy o bloqueo del servidor | Comprueba la conexión y abre una URL en el navegador |
| La tabla corta texto | Es el comportamiento previsto | Usa `--format json` o `--format csv` |
| Windows SmartScreen | Ejecutable nuevo sin firma | Verifica el origen y usa «Ejecutar de todas formas» |

Códigos de salida:

- `0`: correcto (incluido «sin resultados»).
- `1`: error de uso (comando, opción o valor no válido).
- `2`: error al cargar los datos.

## 15. Ejercicios propuestos

1. Busca todos los contactos de España y guárdalos en CSV.
2. Localiza el correo de relación con inversores de Prosegur Cash.
3. Lista los consejeros de Prosegur en JSON y cuenta cuántos hay.
4. Encuentra las oficinas de Estados Unidos y averigua en qué estado está cada ciudad.
5. Comprueba las fuentes y anota cuántas responden correctamente.
6. Cambia el idioma a euskera y explica qué mensajes se traducen.
7. Añade una fuente nueva a `sources.csv`, actualiza `last_checked` y verifica que aparece en `sources`.

## 16. Buenas prácticas y aspectos legales

- Verifica siempre el dato en la fuente original antes de contactar o publicarlo.
- Los datos pueden quedar obsoletos: las empresas cambian teléfonos, sedes y responsables.
- No uses los contactos para envíos masivos no solicitados ni para fines ilícitos.
- Respeta el RGPD y la normativa aplicable: finalidad legítima, minimización y derecho de supresión.
- Este proyecto no está afiliado a Prosegur; es una recopilación independiente de información pública.

## 17. Glosario

- **Contacto:** canal de atención, oficina o servicio con datos de contacto.
- **Persona de referencia:** consejero, directivo o contacto público identificado por su cargo.
- **Fuente:** página oficial de la que procede un dato.
- **Datos integrados:** CSV incluidos dentro del `.exe` o del `.jar`.
- **Datos externos:** carpeta `data` que el programa carga en lugar de los integrados.
- **RFC 4180:** estándar habitual de formato CSV.
