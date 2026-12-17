#!/bin/bash
# Testet die Endpunkte der Zwischenabgabe
# Vorher: docker compose down -v && docker compose up -d   und den Server in IntelliJ starten

URL="http://localhost:8080/api"
JSON="Content-Type: application/json"

echo "=== USER ==="

echo "--- Registrieren user1 (201)"
curl -i -X POST "$URL/users/register" -H "$JSON" -d '{"username":"user1","password":"pass123"}'
echo

echo "--- Nochmal registrieren (409)"
curl -i -X POST "$URL/users/register" -H "$JSON" -d '{"username":"user1","password":"pass123"}'
echo

echo "--- Registrieren ohne Passwort (400)"
curl -i -X POST "$URL/users/register" -H "$JSON" -d '{"username":"user3"}'
echo

echo "--- Registrieren user2 (201)"
curl -i -X POST "$URL/users/register" -H "$JSON" -d '{"username":"user2","password":"pass456"}'
echo

echo "--- Login mit falschem Passwort (401)"
curl -i -X POST "$URL/users/login" -H "$JSON" -d '{"username":"user1","password":"falsch"}'
echo

echo "--- GET auf login (405)"
curl -i "$URL/users/login"
echo

echo "--- Login user1 und user2 (200)"
TOKEN=$(curl -s -X POST "$URL/users/login" -H "$JSON" -d '{"username":"user1","password":"pass123"}' | cut -d'"' -f4)
TOKEN2=$(curl -s -X POST "$URL/users/login" -H "$JSON" -d '{"username":"user2","password":"pass456"}' | cut -d'"' -f4)
echo "Token user1: $TOKEN"
echo "Token user2: $TOKEN2"
echo

echo "=== MEDIA ==="

echo "--- Media ohne Token (401)"
curl -i "$URL/media"
echo

echo "--- Media anlegen als user1 (201)"
curl -i -X POST "$URL/media" -H "$JSON" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Inception","description":"Sci-fi thriller","mediaType":"movie","releaseYear":2010,"genres":["sci-fi","thriller"],"ageRestriction":12}'
echo

echo "--- Media anlegen mit ungueltigem Jahr (400)"
curl -i -X POST "$URL/media" -H "$JSON" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Kaputt","mediaType":"movie","releaseYear":1200,"genres":[],"ageRestriction":12}'
echo

echo "--- Alle Medien (200)"
curl -i "$URL/media" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 holen (200)"
curl -i "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 als user2 aendern (403)"
curl -i -X PUT "$URL/media/1" -H "$JSON" -H "Authorization: Bearer $TOKEN2" \
  -d '{"title":"Gehackt","mediaType":"movie","releaseYear":2010,"genres":[],"ageRestriction":12}'
echo

echo "--- Medium 1 als user1 aendern (200)"
curl -i -X PUT "$URL/media/1" -H "$JSON" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Inception Updated","description":"Updated description","mediaType":"movie","releaseYear":2010,"genres":["sci-fi","action"],"ageRestriction":16}'
echo

echo "--- Nicht vorhandenes Medium aendern (404)"
curl -i -X PUT "$URL/media/999" -H "$JSON" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Gibt es nicht","mediaType":"movie","releaseYear":2010,"genres":[],"ageRestriction":12}'
echo

echo "--- Medium 1 als user2 loeschen (403)"
curl -i -X DELETE "$URL/media/1" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Medium 1 als user1 loeschen (204)"
curl -i -X DELETE "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 nochmal holen (404)"
curl -i "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo

echo "=== LOGOUT ==="

echo "--- Logout user1 (204)"
curl -i -X POST "$URL/users/logout" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Alter Token geht nicht mehr (401)"
curl -i "$URL/media" -H "Authorization: Bearer $TOKEN"
echo
