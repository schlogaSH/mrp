#!/bin/bash
# Testet die Endpunkte der Zwischenabgabe
# Vorher: docker compose up -d   und den Server in IntelliJ starten

URL="http://localhost:8080/api"

echo "--- Registrieren"
curl -i -X POST "$URL/users/register" -H "Content-Type: application/json" -d '{"username":"user1","password":"pass123"}'
echo

echo "--- Nochmal registrieren (soll 409 geben)"
curl -i -X POST "$URL/users/register" -H "Content-Type: application/json" -d '{"username":"user1","password":"pass123"}'
echo

echo "--- Login mit falschem Passwort (soll 401 geben)"
curl -i -X POST "$URL/users/login" -H "Content-Type: application/json" -d '{"username":"user1","password":"falsch"}'
echo

echo "--- Login"
TOKEN=$(curl -s -X POST "$URL/users/login" -H "Content-Type: application/json" -d '{"username":"user1","password":"pass123"}' | cut -d'"' -f4)
echo "Token: $TOKEN"
echo

echo "--- Media ohne Token (soll 401 geben)"
curl -i "$URL/media"
echo

echo "--- Media anlegen"
curl -i -X POST "$URL/media" -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Inception","description":"Sci-fi thriller","mediaType":"movie","releaseYear":2010,"genres":["sci-fi","thriller"],"ageRestriction":12}'
echo

echo "--- Alle Medien"
curl -i "$URL/media" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 holen"
curl -i "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 aendern"
curl -i -X PUT "$URL/media/1" -H "Content-Type: application/json" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Inception Updated","description":"Updated description","mediaType":"movie","releaseYear":2010,"genres":["sci-fi","action"],"ageRestriction":16}'
echo

echo "--- Medium 1 loeschen"
curl -i -X DELETE "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Medium 1 nochmal holen (soll 404 geben)"
curl -i "$URL/media/1" -H "Authorization: Bearer $TOKEN"
echo
