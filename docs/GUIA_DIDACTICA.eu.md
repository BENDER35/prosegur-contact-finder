# Gida didaktikoa — Prosegur Contact Finder

Gida honek urratsez urrats azaltzen du nola instalatu eta erabili bilatzailea Windows zein Linux/macOS sisteman, nola interpretatu emaitzak eta nola mantendu datu-multzoa. Komando-lerroan esperientziarik ez duen jendearentzat pentsatuta dago.

> Hizkuntzak: [Español](GUIA_DIDACTICA.md) · [English](GUIA_DIDACTICA.en.md) · **Euskara** · [Asturianu](GUIA_DIDACTICA.ast.md)

## 1. Zer da eta zertarako balio du?

Prosegur Contact Finder kontsulta-tresna bat da, Prosegur-ek eta haren filialek argitaratutako kontaktu-datuak eta kontseilukide eta zuzendariei buruzko informazio publikoa (erreferentzia-pertsonak) leku bakarrean biltzen dituena.

Galdera hauei erantzuten die:

- Zein da Prosegur-eko inbertitzaile-harremanen posta elektronikoa?
- Zein telefono-zenbaki dago Txileko bezero-arretarako?
- Nork zuzentzen du Prosegur Cash-eko kontseilua?
- Zein bulego ditu Prosegur-ek Estatu Batuetan?
- Zein orrialde ofizialetatik dator datu bakoitza?

Tresnak **ez du weba denbora errealean arakatzen**: egiaztatutako datu-multzo batekin lan egiten du, programan integratuta. `check-sources` komandoak iturrien URLak oraindik irisgarriak diren egiaztatzen du.

## 2. Baldintzak

### Windows

- Windows 10 edo 11 (64 biteko).
- Ez da .NET instalatu behar: `.exe` autosufizientea da.

### Linux/macOS

- Java 17 edo berriagoa. Egiaztatu:

```bash
java -version
```

Ez baduzu, instalatu OpenJDK zure pakete-kudeatzailetik edo <https://adoptium.net> helbidetik.

## 3. Instalazioa

### 3.1 Windows

1. Deskargatu `prosegur-contact-finder-1.0.0.zip` release ataletik.
2. Egin klik eskuineko botoiarekin eta aukeratu **Extract All**.
3. Ireki `windows` karpeta.
4. Egin klik Explorerren helbide-barran, idatzi `powershell` eta sakatu Enter. PowerShell ireki eta `cd` erabil dezakezu ere.

Egiaztatu:

```powershell
.\prosegur-contact-finder.exe version
```

> SmartScreen-ek abisu bat erakusten badu exekutagarri berri eta sinatu gabea delako, egiaztatu biltegi ofizialetik deskargatu duzula eta aukeratu **More info → Run anyway**.

### 3.2 Linux/macOS

1. Deskargatu eta deskonprimitu ZIPa:

```bash
unzip prosegur-contact-finder-1.0.0.zip
cd prosegur-contact-finder-1.0.0/linux
```

2. Eman exekuzio-baimena abiarazleari (lehen aldiz soilik):

```bash
chmod +x prosegur-contact-finder
```

3. Egiaztatu:

```bash
./prosegur-contact-finder version
```

## 4. Lehen kontsulta

Bilatu Christian Gut Revoredo, Prosegur eta Prosegur Cash-en kontseiluetan agertzen dena.

**Windows:**

```powershell
.\prosegur-contact-finder.exe search "Christian Gut"
```

**Linux/macOS:**

```bash
./prosegur-contact-finder search "Christian Gut"
```

Irteera gutxi gorabehera:

```
Datos: externos: .../data
Consulta: Christian Gut
Resultados: 2

Tipo    | Nombre                 | Cargo o servicio               | Organización  | País   | ...
--------+------------------------+--------------------------------+---------------+--------+----
Persona | Christian Gut Revoredo | Consejero Delegado y Consejer… | Prosegur      | Global | ...
Persona | Christian Gut Revoredo | Presidente y Consejero Ejecut… | Prosegur Cash | Global | ...
```

### Irteera nola irakurri

- **Datos:** datu integratuak edo kanpoko karpeta erabiltzen ari den adierazten du.
- **Consulta:** sartu dituzun terminoak.
- **Resultados:** bat-etortze kopuru osoa.
- **Tipo:** `Contacto` (kanala, bulegoa, zerbitzua) edo `Persona` (kontseilukidea, zuzendaria, kontaktu publikoa).
- **Fuente:** datua egiaztatu zen URL ofiziala.

Taulak zutabe luzeak `…`-rekin mozten ditu terminalean sartzeko. Eremu guztiak ikusteko erabili JSON edo CSV.

## 5. Termino anitzeko bilaketa

Termino guztiek erregistroan nonbait agertu behar dute. Bilaketak ez ditu maiuskulak ez azentuak bereizten.

```bash
./prosegur-contact-finder search "madrid bulegoa"
./prosegur-contact-finder search "cash mexico"
./prosegur-contact-finder search "inbertitzaile"
```

Bat-etortzerik ez badago `Sin resultados.` ikusiko duzu eta programak arrakastaz amaituko du (0 kodea).

## 6. Iragaztea

### Herrialdearen arabera

```bash
./prosegur-contact-finder contacts --country ES
./prosegur-contact-finder contacts --country MX
./prosegur-contact-finder people --country global
```

Kodea (`ES`, `MX`, `US`) zein izena (`España`, `México`, `Estados Unidos`) onartzen dira.

### Kontaktu-kategoriaren arabera

```bash
./prosegur-contact-finder contacts --category investor_relations
./prosegur-contact-finder contacts --category office
./prosegur-contact-finder contacts --category cash
```

Kategoria ohikoak: `office`, `customer_service`, `security`, `cash`, `alarms`, `commercial`, `careers`, `investor_relations`, `press`, `ethics`.

### Pertsonen arloaren arabera

```bash
./prosegur-contact-finder people --area board
./prosegur-contact-finder people --area executive
```

Arloak: `board`, `executive`, `management`, `contact`.

### Emaitzak mugatzea

```bash
./prosegur-contact-finder contacts --country US --limit 5
./prosegur-contact-finder list --limit 0     # denak
```

## 7. Irteera-formatuak

### Taula

Lehenetsia, pantailan irakurtzeko.

### JSON

```bash
./prosegur-contact-finder people --area board --format json
```

Egitura:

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

JSON beste programekin integratzeko erabilgarria da. Egiaztatu `python3 -m json.tool` edo `jq`-rekin.

### CSV

```bash
./prosegur-contact-finder contacts --country MX --format csv > mexico.csv
```

Emaitza zuzenean irekitzen da Excel, LibreOffice edo Google Sheets-en. Komak edo komatxoak dituzten eremuak RFC 4180 arabera komatxoatzen dira.

## 8. Iturriak kontsultatzea

```bash
./prosegur-contact-finder sources
```

Iturri bakoitzaren izenburua, URLa, mota eta azken egiaztapen-data erakusten ditu.

URLak erantzuten duten egiaztatzeko (interneta behar da):

```bash
./prosegur-contact-finder check-sources --timeout 15
```

Adibidea:

```
[OK (200)] Prosegur - Contacto Inversores - https://www.prosegur.com/...
[OK (200)] Prosegur España - Contacto - https://www.prosegur.es/contacto
...
Fuentes verificadas: 29 OK, 2 con error.
```

Errore bat URLa aldatu delako, blokeo aldi baterakoa delako edo webguneak JavaScript eskatzen duelako izan daiteke. Ireki URLa nabigatzailean eta eguneratu `sources.csv` behar izanez gero.

## 9. Estatistikak

```bash
./prosegur-contact-finder stats
./prosegur-contact-finder stats --format json
```

Zenbat kontaktu, pertsona eta iturri dauden eta nola banatzen diren herrialde, kategoria eta arloaren arabera erakusten du. Hutsuneak detektatzeko erabilgarria (adibidez, bulegorik erregistratu ez duten herrialdeak).

## 10. Hizkuntzak

Interfazea gaztelaniaz (`es`), ingelesez (`en`), euskaraz (`eu`) eta asturieraz (`ast`) dago:

```bash
./prosegur-contact-finder --lang en --help
./prosegur-contact-finder --lang eu stats
./prosegur-contact-finder --lang ast search Madrid
```

`--lang` gabe sistemaren hizkuntza detektatzen da; lauetako bat ez bada, gaztelania erabiltzen da. Datuak (izenak, karguak, helbideak) jatorrizko hizkuntzan erakusten dira.

## 11. Zure datuak erabiltzea

Programak CSVak ordena honetan bilatzen ditu:

1. `--data <direktorioa>`
2. `PROSEGUR_DATA` ingurune-aldagaia
3. `data` karpeta exekutagarriaren ondoan
4. Datu integratuak

Adibidea:

```bash
./prosegur-contact-finder --data ./nire-datuak search "Madrid"
```

```powershell
.\prosegur-contact-finder.exe --data C:\nire-datuak search "Madrid"
```

Karpetak gutxienez `contacts.csv` eduki behar du. `people.csv` edo `sources.csv` falta badira, atal horiek hutsik egongo dira. Mantendu jatorrizko goiburuak.

## 12. Datu-multzoa mantentzea

1. **Kokatu balioa** webgune ofizialean (`source_url` erabili).
2. **Editatu CSVa** UTF-8 errespetatzen duen editorearekin (VS Code, LibreOffice "Save as CSV").
3. **Ez aldatu lehendik dauden `id`ak**: erregistroak identifikatzeko erabiltzen dira.
4. **Gehitu iturria** `sources.csv` fitxategian berria bada.
5. **Eguneratu `last_checked`** data ISO formatuan (`YYYY-MM-DD`).
6. **Egiaztatu** zutabe-kopurua goiburuarekin bat datorrela.
7. **Probatu** `scripts/test.sh`-rekin biltegitik lan egiten baduzu.
8. **Berriz konpilatu** aldaketak binarioetan integratzeko.

### Kalitate-arauak

- Enpresak ofizialki argitaratutako informazioa soilik.
- Ez etxeko telefono, argitaratu gabeko posta elektroniko pertsonal edo informazio pribaturik.
- Erregistro bat kanal/bulego/pertsona bakoitzeko.
- Data ISO formatuan (`2026-12-09`).
- Ohar labur eta egiaztagarriak.

## 13. Iturburutik konpilatzea

```bash
git clone https://github.com/BENDER35/prosegur-contact-finder.git
cd prosegur-contact-finder

scripts/build-all.sh
scripts/test.sh
```

- Java: `javac` eta `jar` (JDK 17+). Ez du Mavenik ez kanpoko libreriarik erabiltzen.
- .NET: SDK 8+; `win-x64` `.exe` autosufizientea sortzen du.

JARa soilik:

```bash
scripts/build-java.sh
java -jar java/dist/prosegur-contact-finder.jar --help
```

## 14. Arazoen konponbidea

| Sintoma | Kausa probablea | Konponbidea |
|---|---|---|
| `java: command not found` | Java ez dago instalatuta | Instalatu JDK 17+ eta ireki terminala berriro |
| `Permission denied` Linuxen | Exekuzio-baimena falta da | `chmod +x prosegur-contact-finder` |
| `Data not found` | `--data` karpetak ez du `contacts.csv` | Egiaztatu bidea edo erabili datu integratuak |
| Azentu arraroak Windowsen | Kontsolaren kodeketa zaharra | Erabili Windows Terminal edo PowerShell 7; programak UTF-8 behartzen du |
| `check-sources` guztiek huts egiten dute | Sarearik ez, proxy edo blokeoa | Egiaztatu konexioa eta ireki URLa nabigatzailean |
| Taulak testua mozten du | Espero den portaera | Erabili `--format json` edo `--format csv` |
| Windows SmartScreen | Exekutagarri berria sinatu gabe | Egiaztatu jatorria eta aukeratu "Run anyway" |

Irteera-kodeak:

- `0`: zuzena ("emaitzarik ez" barne).
- `1`: erabilera-errorea (komando, aukera edo balio baliogabea).
- `2`: datuak kargatzeko errorea.

## 15. Ariketa proposatuak

1. Bilatu Espainiako kontaktu guztiak eta gorde CSV formatuan.
2. Aurkitu Prosegur Cash-eko inbertitzaile-harremanen posta elektronikoa.
3. Zerrendatu Prosegur-eko kontseilukideak JSON formatuan eta zenbatu.
4. Aurkitu Estatu Batuetako bulegoak eta zehaztu hiriburu bakoitzaren estatua.
5. Egiaztatu iturriak eta idatzi zenbat erantzuten duten behar bezala.
6. Aldatu interfazea euskarara eta azaldu zein mezu itzultzen diren.
7. Gehitu iturri berri bat `sources.csv` fitxategian, eguneratu `last_checked` eta egiaztatu `sources` komandoan agertzen dela.

## 16. Jardunbide egokiak eta alderdi legalak

- Egiaztatu beti balioa jatorrizko iturrian harremanetan jarri edo argitaratu aurretik.
- Datuak zaharkituta egon daitezke: enpresek telefonoak, egoitzak eta arduradunak aldatzen dituzte.
- Ez erabili kontaktuak eskatu gabeko mezu masiboetarako edo legez kontrako helburuetarako.
- Errespetatu DBEO eta aplikagarria den legeria: helburu legitimoak, minimizazioa eta ezabatzeko eskubidea.
- Proiektu hau ez dago Prosegur-ekin lotuta; informazio publikoaren bilduma independentea da.

## 17. Hiztegia

- **Kontaktua:** bezero-arretarako kanala, bulegoa edo zerbitzua, kontaktu-datuekin.
- **Erreferentzia-pertsona:** karguaren arabera identifikatutako kontseilukidea, zuzendaria edo kontaktu publikoa.
- **Iturria:** datua datorren orrialde ofiziala.
- **Datu integratuak:** `.exe` edo `.jar` barruan sartutako CSVak.
- **Kanpoko datuak:** programak datu integratuen ordez kargatzen duen `data` karpeta.
- **RFC 4180:** CSV formatuaren estandar ohikoa.
