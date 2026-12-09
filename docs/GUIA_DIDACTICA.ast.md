# Guía didáutica — Prosegur Contact Finder

Esta guía esplica, paso a pasu, cómo instalar y utilizar el buscador tanto en Windows como en Linux/macOS, cómo interpretar los resultaos y cómo caltener el conxuntu de datos. Ta pensada pa persones ensin esperiencia previa n'herramientess de llinia de comandos.

> Llingües: [Español](GUIA_DIDACTICA.md) · [English](GUIA_DIDACTICA.en.md) · [Euskara](GUIA_DIDACTICA.eu.md) · **Asturianu**

## 1. ¿Qué ye y pa qué sirve?

Prosegur Contact Finder ye una ferramienta de consulta qu'axunta, nun únicu llugar, datos de contautu publicaos por Prosegur y les sos filiales, amás d'información pública sobre conseyeros y directivos (persones de referencia).

Permite responder preguntes como:

- ¿Cuál ye'l corréu de rellación con inversores de Prosegur?
- ¿Qué teléfonu d'atención al cliente hai en Chile?
- ¿Quién preside'l conseyu de Prosegur Cash?
- ¿Qué oficines tien Prosegur n'Estaos Xuníos?
- ¿De qué páxina oficial sale cada datu?

La ferramienta **nun rastrexar la web en tiempu real**: trabaya con un conxuntu de datos verificáu ya incluyíu nel programa. El comandu `check-sources` sirve pa comprobar que les URLs d'orixe siguen actives.

## 2. Requisitos

### Windows

- Windows 10 u 11 (64 bits).
- Nun fai falta instalar .NET: el `.exe` ye autosuficiente.

### Linux/macOS

- Java 17 o superior. Comprueba con:

```bash
java -version
```

Si nun lu tienes, instala OpenJDK dende'l xestor de paquetes de la to distribución o dende <https://adoptium.net>.

## 3. Instalación

### 3.1 Windows

1. Descarga `prosegur-contact-finder-1.0.0.zip` dende la seición de releases.
2. Fai clic derechu y escueye **Extract All**.
3. Abre la carpeta `windows`.
4. Fai clic na barra de direiciones del Explorador, escribe `powershell` y pulsa Enter. Tamién pues abrir PowerShell y navegar con `cd`.

Pa comprobar que funciona:

```powershell
.\prosegur-contact-finder.exe version
```

> Si Windows amuesa un avisu de SmartScreen por ser un executable nuevu, revisa que lo descargasti del repositoriu oficial y escueye **More info → Run anyway**.

### 3.2 Linux/macOS

1. Descarga y descomprime'l ZIP:

```bash
unzip prosegur-contact-finder-1.0.0.zip
cd prosegur-contact-finder-1.0.0/linux
```

2. Da permisos d'execución al llanzador (solo la primer vegada):

```bash
chmod +x prosegur-contact-finder
```

3. Comprueba que funciona:

```bash
./prosegur-contact-finder version
```

## 4. Primer consulta

Vamos buscar a Christian Gut Revoredo, qu'apaez nos consejos de Prosegur y Prosegur Cash.

**Windows:**

```powershell
.\prosegur-contact-finder.exe search "Christian Gut"
```

**Linux/macOS:**

```bash
./prosegur-contact-finder search "Christian Gut"
```

Resultáu aproximáu:

```
Datos: externos: .../data
Consulta: Christian Gut
Resultados: 2

Tipo    | Nombre                 | Cargo o servicio               | Organización  | País   | ...
--------+------------------------+--------------------------------+---------------+--------+----
Persona | Christian Gut Revoredo | Consejero Delegado y Consejer… | Prosegur      | Global | ...
Persona | Christian Gut Revoredo | Presidente y Consejero Ejecut… | Prosegur Cash | Global | ...
```

### Cómo lleer la salida

- **Datos:** indica si s'usen los datos integraos o una carpeta esterna.
- **Consulta:** los términos introducíos.
- **Resultados:** númberu total de coincidencies.
- **Tipo:** `Contacto` (canal, oficina, serviciu) o `Persona` (conseyu, directivu, contautu públicu).
- **Fuente:** URL oficial onde se verificó'l datu.

La tabla trunca les columnes llargues con `…` pa que quepa na terminal. Pa ver tolos campos usa JSON o CSV.

## 5. Buscar con dellos términos

Toos los términos tienen d'apaecer nel rexistru, en cualquier campu. Nun estrema mayúscules nin tildes.

```bash
./prosegur-contact-finder search "madrid oficina"
./prosegur-contact-finder search "cash mexico"
./prosegur-contact-finder search "accionistas"
```

Si nun hai coincidencies verás `Sin resultados.` y el programa termina correctamente (códigu 0).

## 6. Filtrar

### Por país

```bash
./prosegur-contact-finder contacts --country ES
./prosegur-contact-finder contacts --country MX
./prosegur-contact-finder people --country global
```

Acéptase'l códigu (`ES`, `MX`, `US`) o'l nome (`España`, `México`, `Estados Unidos`).

### Por categoría de contautu

```bash
./prosegur-contact-finder contacts --category investor_relations
./prosegur-contact-finder contacts --category office
./prosegur-contact-finder contacts --category cash
```

Categoríes habituales: `office`, `customer_service`, `security`, `cash`, `alarms`, `commercial`, `careers`, `investor_relations`, `press`, `ethics`.

### Por área de persones

```bash
./prosegur-contact-finder people --area board
./prosegur-contact-finder people --area executive
```

Árees: `board` (conseyu), `executive` (direición), `management` (xerencia), `contact` (contautu públicu).

### Llendar resultaos

```bash
./prosegur-contact-finder contacts --country US --limit 5
./prosegur-contact-finder list --limit 0     # toos
```

## 7. Formatos de salida

### Tabla

Ye'l formatu por defeutu, pensáu pa lleer en pantalla.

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

JSON ye útil pa integrar la ferramienta con otros programes. Pues validalu con `python3 -m json.tool` o `jq`.

### CSV

```bash
./prosegur-contact-finder contacts --country MX --format csv > mexico.csv
```

El ficheru resultante ábrese directamente n'Excel, LibreOffice o Google Sheets. Los campos con comes o comines entrecomíllense según l'estándar RFC 4180.

## 8. Consultar les fontes

```bash
./prosegur-contact-finder sources
```

Amuesa'l títulu, la URL, el tipu y la fecha de última comprobación de cada fonte.

Pa verificar que les URLs respuenden (necesita internet):

```bash
./prosegur-contact-finder check-sources --timeout 15
```

Exemplu de salida:

```
[OK (200)] Prosegur - Contacto Inversores - https://www.prosegur.com/...
[OK (200)] Prosegur España - Contacto - https://www.prosegur.es/contacto
...
Fuentes verificadas: 29 OK, 2 con error.
```

Un error pue debese a un cambéu d'URL, a un bloquéu temporal o a que la web esixe JavaScript. Nesi casu, abre la URL nel navegador y actualiza `sources.csv` si fai falta.

## 9. Estadístiques

```bash
./prosegur-contact-finder stats
./prosegur-contact-finder stats --format json
```

Amuesa cuántos contactos, persones y fontes hai, y la so distribución por país, categoría y área. Ye útil pa detectar buecos (por exemplu, países ensin oficina rexistrada).

## 10. Llingües

La interfaz ta disponible en castellanu (`es`), inglés (`en`), vascu (`eu`) y asturianu (`ast`):

```bash
./prosegur-contact-finder --lang en --help
./prosegur-contact-finder --lang eu stats
./prosegur-contact-finder --lang ast search Madrid
```

Ensin `--lang`, detéctase la llingua del sistema; si nun coincide con nenguna de les cuatro, úsase castellanu. Los datos (nomes, cargos, direiciones) amuésense na so llingua orixinal.

## 11. Usar datos propios

El programa busca los CSV nesti orde:

1. `--data <direutoriu>`
2. Variable `PROSEGUR_DATA`
3. Carpeta `data` xunto al executable
4. Datos integraos

Exemplu:

```bash
./prosegur-contact-finder --data ./los-mios-datos search "Madrid"
```

```powershell
.\prosegur-contact-finder.exe --data C:\los-mios-datos search "Madrid"
```

La carpeta tien de contener a lo menos `contacts.csv`. Si falten `people.csv` o `sources.csv`, eses seiciones quedarán vacíes. Calten les cabeceres orixinales.

## 12. Caltener el conxuntu de datos

1. **Alcontra'l datu** na web oficial (usa `source_url`).
2. **Edita'l CSV** con un editor que respete UTF-8 (VS Code, LibreOffice «Save as CSV»).
3. **Nun cambees los `id`** esistente: úsense pa identificar rexistros.
4. **Amiesta la fonte** en `sources.csv` si ye nueva.
5. **Actualiza `last_checked`** cola fecha (`AAAA-MM-DD`).
6. **Valida** que'l númberu de columnes coincide cola cabecera.
7. **Prueba** con `scripts/test.sh` si trabayes dende'l repositoriu.
8. **Recompila** pa integrar los cambeos nos binarios.

### Regles de calidá

- Solo datos publicaos oficialmente pola empresa.
- Nada de teléfonos particulares, correos personales non publicaos nin información privada.
- Un rexistru por canal/oficina/persona.
- Feches en formatu ISO (`2026-12-09`).
- Notes curties y verificables.

## 13. Compilar dende'l códigu

```bash
git clone https://github.com/BENDER35/prosegur-contact-finder.git
cd prosegur-contact-finder

scripts/build-all.sh
scripts/test.sh
```

- Java: `javac` y `jar` (JDK 17+). Nun usa Maven nin llibreríes esternes.
- .NET: SDK 8+; xenera un `.exe` autosuficiente pa `win-x64`.

Si solo quies el JAR:

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help
```

## 14. Resolución de problemes

| Síntoma | Causa probable | Solución |
|---|---|---|
| `java: command not found` | Java non instaláu | Instala JDK 17+ y vuelve abrir la terminal |
| `Permission denied` en Linux | Falta permisu d'execución | `chmod +x prosegur-contact-finder` |
| `Data not found` | `--data` apunta a una carpeta ensin `contacts.csv` | Revisa la ruta o usa los datos integraos |
| Acentos raros en Windows | Consola con codificación antigua | Usa Windows Terminal o PowerShell 7; el programa fuerza UTF-8 |
| `check-sources` falla en toes | Ensin rede, proxy o bloquéu del servidor | Comprueba la conexón y abre una URL nel navegador |
| La tabla corta testu | Ye'l comportamientu previstu | Usa `--format json` o `--format csv` |
| Windows SmartScreen | Executable nuevu ensin firma | Verifica l'orixe y usa «Run anyway» |

Códigos de salida:

- `0`: correcto (incluyíu «ensin resultaos»).
- `1`: error d'usu (comandu, opción o valor non válidu).
- `2`: error al cargar los datos.

## 15. Exercicios propuestos

1. Busca tolos contactos d'España y guárdalos en CSV.
2. Alcontra'l corréu de rellación con inversores de Prosegur Cash.
3. Llista los conseyeros de Prosegur en JSON y cunta cuántos hai.
4. Alcontra les oficines d'Estaos Xuníos y averigua en qué estáu ta cada ciudá.
5. Comprueba les fontes y anota cuántes respuenden correctamente.
6. Cambia la llingua a asturianu y esplica qué mensaxes se traducen.
7. Amiesta una fonte nueva a `sources.csv`, actualiza `last_checked` y verifica qu'apaez en `sources`.

## 16. Bones práctiques y aspeutos llegales

- Verifica siempre el datu na fonte orixinal enantes de contactar o publicar.
- Los datos pueden quedar obsoletos: les empreses cambien teléfonos, sedes y responsables.
- Nun uses los contactos pa unvíos masivos non solicitaos nin pa fines ilícitos.
- Respeta'l RGPD y la normativa aplicable: finalidá llexítima, minimización y derechu de supresión.
- Esti proyectu nun ta afiliáu a Prosegur; ye una recopilación independiente d'información público.

## 17. Glosariu

- **Contautu:** canal d'atención, oficina o serviciu con datos de contautu.
- **Persona de referencia:** conseyu, directivu o contautu públicu identificáu pol so cargu.
- **Fonte:** páxina oficial de la que procede un datu.
- **Datos integraos:** CSV incluyíos dientro del `.exe` o del `.jar`.
- **Datos esternos:** carpeta `data` que'l programa carga en llugar de los integraos.
- **RFC 4180:** estándar habitual de formatu CSV.
