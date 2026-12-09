# Changelog

## [1.0.0] - 2026-12-09

Primera versión pública.

### Añadido

- Buscador de contactos y personas de referencia de Prosegur.
- 72 contactos, 24 personas y 31 fuentes oficiales documentadas.
- Implementación .NET autocontenida para Windows (`win-x64`, un solo `.exe`).
- Implementación Java sin dependencias para Linux/macOS (JAR ejecutable).
- Comandos `search`, `list`, `contacts`, `people`, `sources`, `check-sources`, `stats`, `version` y `help`.
- Filtros por país, categoría, área y tipo; límite de resultados.
- Salida en tabla, JSON y CSV.
- Interfaz en español, inglés, euskera y asturiano.
- Datos integrados con posibilidad de sustituirlos mediante `--data` o `PROSEGUR_DATA`.
- Comprobación opcional de disponibilidad de las fuentes.
- Scripts de compilación, pruebas y empaquetado.
- Documentación y guías didácticas en cuatro idiomas.
- Espejo automático bidireccional GitHub ↔ GitLab.
