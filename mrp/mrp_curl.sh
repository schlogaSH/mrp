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

echo "=== RATINGS ==="

echo "--- Neues Medium als user1 anlegen"
MEDIA_ID=$(curl -s -X POST "$URL/media" -H "$JSON" -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"Interstellar","description":"Space","mediaType":"movie","releaseYear":2014,"genres":["sci-fi"],"ageRestriction":12}' | grep -o '[0-9]*')
echo "Media id: $MEDIA_ID"
echo

echo "--- user2 bewertet das Medium (201)"
RATING_ID=$(curl -s -X POST "$URL/media/$MEDIA_ID/rate" -H "$JSON" -H "Authorization: Bearer $TOKEN2" \
  -d '{"stars":5,"comment":"Grossartig!"}' | grep -o '[0-9]*')
echo "Rating id: $RATING_ID"
echo

echo "--- user2 bewertet nochmal (409)"
curl -i -X POST "$URL/media/$MEDIA_ID/rate" -H "$JSON" -H "Authorization: Bearer $TOKEN2" -d '{"stars":4}'
echo

echo "--- Bewertung mit 6 Sternen (400)"
curl -i -X POST "$URL/media/$MEDIA_ID/rate" -H "$JSON" -H "Authorization: Bearer $TOKEN" -d '{"stars":6}'
echo

echo "--- user1 bewertet mit 3 Sternen (201)"
curl -i -X POST "$URL/media/$MEDIA_ID/rate" -H "$JSON" -H "Authorization: Bearer $TOKEN" -d '{"stars":3,"comment":"Ganz ok"}'
echo

echo "--- Ratings als user1 ansehen, Kommentar von user2 noch versteckt (200)"
curl -i "$URL/media/$MEDIA_ID/ratings" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user1 will den Kommentar von user2 bestaetigen (403)"
curl -i -X POST "$URL/ratings/$RATING_ID/confirm" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user2 bestaetigt seinen Kommentar (200)"
curl -i -X POST "$URL/ratings/$RATING_ID/confirm" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Ratings als user1 ansehen, Kommentar jetzt sichtbar (200)"
curl -i "$URL/media/$MEDIA_ID/ratings" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user1 aendert das Rating von user2 (403)"
curl -i -X PUT "$URL/ratings/$RATING_ID" -H "$JSON" -H "Authorization: Bearer $TOKEN" -d '{"stars":1}'
echo

echo "--- user2 aendert sein Rating (200)"
curl -i -X PUT "$URL/ratings/$RATING_ID" -H "$JSON" -H "Authorization: Bearer $TOKEN2" -d '{"stars":4,"comment":"Sehr gut"}'
echo

echo "--- user1 liked das Rating von user2 (201)"
curl -i -X POST "$URL/ratings/$RATING_ID/like" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user1 liked nochmal (409)"
curl -i -X POST "$URL/ratings/$RATING_ID/like" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user2 liked sein eigenes Rating (400)"
curl -i -X POST "$URL/ratings/$RATING_ID/like" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Medium mit Durchschnittsbewertung (200, averageScore 3.5)"
curl -i "$URL/media/$MEDIA_ID" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user1 loescht das Rating von user2 (403)"
curl -i -X DELETE "$URL/ratings/$RATING_ID" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user2 loescht sein Rating (204)"
curl -i -X DELETE "$URL/ratings/$RATING_ID" -H "Authorization: Bearer $TOKEN2"
echo

echo "=== FAVORITEN ==="

echo "--- user2 markiert das Medium als Favorit (201)"
curl -i -X POST "$URL/media/$MEDIA_ID/favorite" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- nochmal als Favorit markieren (409)"
curl -i -X POST "$URL/media/$MEDIA_ID/favorite" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- nicht vorhandenes Medium als Favorit (404)"
curl -i -X POST "$URL/media/999/favorite" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Favoritenliste von user2 (200)"
curl -i "$URL/users/favorites" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Medium mit favoriteCount 1 (200)"
curl -i "$URL/media/$MEDIA_ID" -H "Authorization: Bearer $TOKEN"
echo

echo "--- user2 entfernt den Favoriten (204)"
curl -i -X DELETE "$URL/media/$MEDIA_ID/favorite" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- nochmal entfernen (404)"
curl -i -X DELETE "$URL/media/$MEDIA_ID/favorite" -H "Authorization: Bearer $TOKEN2"
echo

echo "=== PROFIL ==="

echo "--- user2 bewertet das Medium nochmal fuer die Statistik (201)"
curl -i -X POST "$URL/media/$MEDIA_ID/rate" -H "$JSON" -H "Authorization: Bearer $TOKEN2" -d '{"stars":4,"comment":"Wieder gesehen"}'
echo

echo "--- Profil von user2 mit Statistiken (200)"
curl -i "$URL/users/profile" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- E-Mail aendern (200)"
curl -i -X PUT "$URL/users/profile" -H "$JSON" -H "Authorization: Bearer $TOKEN2" -d '{"email":"user2@example.com"}'
echo

echo "--- ungueltige E-Mail (400)"
curl -i -X PUT "$URL/users/profile" -H "$JSON" -H "Authorization: Bearer $TOKEN2" -d '{"email":"keine-email"}'
echo

echo "--- Rating-Verlauf von user2 (200)"
curl -i "$URL/users/ratings" -H "Authorization: Bearer $TOKEN2"
echo

echo "--- Profil ohne Token (401)"
curl -i "$URL/users/profile"
echo

echo "=== LOGOUT ==="

echo "--- Logout user1 (204)"
curl -i -X POST "$URL/users/logout" -H "Authorization: Bearer $TOKEN"
echo

echo "--- Alter Token geht nicht mehr (401)"
curl -i "$URL/media" -H "Authorization: Bearer $TOKEN"
echo
