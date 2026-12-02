# Media Ratings Platform (MRP)

Semesterprojekt SWEN1, Zwischenabgabe.

GitHub: https://github.com/DEIN-NAME/mrp   <- noch eintragen!

## Starten

1. Datenbank starten: `docker compose up -d`
2. Projekt in IntelliJ als Maven Projekt oeffnen und `Main` starten
3. Server laeuft auf `http://localhost:8080/api`
4. Testen mit `./mrp_curl.sh` (Git Bash unter Windows)

Wenn die Tabellen geaendert werden: `docker compose down -v` und neu starten,
weil das init.sql nur beim allerersten Start ausgefuehrt wird.
