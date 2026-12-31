# Media Ratings Platform (MRP)

Semesterprojekt SWEN1.

GitHub: https://github.com/schlogaSH/mrp

## Starten

1. Datenbank starten: `docker compose up -d`
2. Projekt in IntelliJ als Maven Projekt oeffnen und `Main` starten
3. Server laeuft auf `http://localhost:8080/api`
4. Testen mit `./mrp_curl.sh` (Git Bash unter Windows)

Wenn die Tabellen geaendert werden: `docker compose down -v` und neu starten,
weil das init.sql nur beim allerersten Start ausgefuehrt wird.

## Datenbank-Konfiguration

Die Verbindung kann ueber Umgebungsvariablen geaendert werden:
`DB_URL`, `DB_USER`, `DB_PASSWORD`. Ohne diese Variablen gelten die Werte
aus der `docker-compose.yml` (localhost:5432, Datenbank/User/Passwort `mrp`).

## Endpunkte

| Methode | Route | Token | Antwort |
|---|---|---|---|
| POST | /api/users/register | nein | 201, 400, 409 |
| POST | /api/users/login | nein | 200 + Token, 400, 401 |
| POST | /api/users/logout | ja | 204, 401 |
| GET | /api/media | ja | 200 |
| POST | /api/media | ja | 201, 400 |
| GET | /api/media/{id} | ja | 200, 404 |
| PUT | /api/media/{id} | ja, nur Ersteller | 200, 400, 403, 404 |
| DELETE | /api/media/{id} | ja, nur Ersteller | 204, 403, 404 |
| POST | /api/media/{id}/rate | ja | 201, 400, 404, 409 |
| GET | /api/media/{id}/ratings | ja | 200, 404 |
| PUT | /api/ratings/{id} | ja, nur Ersteller | 200, 400, 403, 404 |
| DELETE | /api/ratings/{id} | ja, nur Ersteller | 204, 403, 404 |
| POST | /api/ratings/{id}/confirm | ja, nur Ersteller | 200, 403, 404 |
| POST | /api/ratings/{id}/like | ja | 201, 400, 404, 409 |
| POST | /api/media/{id}/favorite | ja | 201, 404, 409 |
| DELETE | /api/media/{id}/favorite | ja | 204, 404 |
| GET | /api/users/favorites | ja | 200 |
| GET | /api/users/profile | ja | 200 |
| PUT | /api/users/profile | ja | 200, 400 |
| GET | /api/users/ratings | ja | 200 |

Falsche HTTP-Methode: 405. Datenbankfehler: 500.

## Tests

Unit-Tests liegen unter `src/test/java` und laufen in IntelliJ per Rechtsklick
auf den Ordner -> Run 'All Tests' oder mit `mvn test`. Die Repositories werden
mit Mockito gemockt, eine Datenbank ist dafuer nicht noetig.
