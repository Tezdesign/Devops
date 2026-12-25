#!/bin/sh
# Test d'integration : frontend (nginx) -> backend -> MySQL, sur l'application deployee.
# Usage : sh test-integration.sh http://adresse:port
set -eu

url=${1:?usage: sh test-integration.sh http://adresse:port}
api="$url/api/entreprise"
nom="test-integration-$(date +%s)-$$"
id=""

appel() { curl -fsS --max-time 10 --retry 5 --retry-delay 3 "$@"; }

# supprime l'entreprise de test meme si le test echoue en route
nettoie() { [ -z "$id" ] || curl -fsS --max-time 10 -X DELETE "$api/delete/$id" >/dev/null || true; }
trap nettoie EXIT

echo "1. page d'accueil"
appel "$url/" >/dev/null

echo "2. ajout d'une entreprise"
reponse=$(curl -fsS --max-time 10 -H 'Content-Type: application/json' \
    -d "{\"nom\":\"$nom\",\"adresse\":\"Tunis\"}" "$api/add")
id=$(printf '%s' "$reponse" | grep -o '"id":[0-9]*' | head -n 1 | cut -d: -f2)
[ -n "$id" ] || { echo "pas d'id dans la reponse : $reponse"; exit 1; }

echo "3. relecture depuis la base (id $id)"
appel "$api/get/$id" | grep -q "$nom" || { echo "entreprise introuvable"; exit 1; }

echo "4. suppression"
appel -X DELETE "$api/delete/$id" >/dev/null
if appel "$api/all" | grep -q "$nom"; then echo "entreprise toujours presente"; exit 1; fi
id=""

echo "TEST D'INTEGRATION OK"
