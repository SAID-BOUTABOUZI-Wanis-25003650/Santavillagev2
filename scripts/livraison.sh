#!/usr/bin/env bash
# Génère l'archive ZIP de livraison (AMeTICE) : sources, tests, projet Eclipse,
# documentation et Javadoc. Usage :
#   scripts/livraison.sh "Nom1 Prénom1" "Nom2 Prénom2" "Nom3 Prénom3"
# Les noms doivent être donnés dans l'ordre lexicographique des noms de famille.
set -euo pipefail

if [ "$#" -lt 1 ]; then
    echo "Usage : $0 \"Nom1 Prénom1\" [\"Nom2 Prénom2\" \"Nom3 Prénom3\"]" >&2
    exit 1
fi

cd "$(dirname "$0")/.."
archive_name="$1"
shift
for member in "$@"; do
    archive_name="$archive_name – $member"
done

mvn -B -q clean verify javadoc:javadoc

work_dir="$(mktemp -d)"
target_dir="$work_dir/$archive_name"
mkdir -p "$target_dir"
git archive --format=tar HEAD | tar -x -C "$target_dir"
mkdir -p "$target_dir/docs/javadoc" "$target_dir/docs/couverture"
cp -R target/reports/apidocs/. "$target_dir/docs/javadoc/"
cp -R target/site/jacoco/. "$target_dir/docs/couverture/"
git remote get-url origin > "$target_dir/URL-DEPOT-GIT.txt"

(cd "$work_dir" && zip -q -r "$archive_name.zip" "$archive_name")
mv "$work_dir/$archive_name.zip" .
rm -rf "$work_dir"
size=$(du -k "$archive_name.zip" | cut -f1)
echo "Archive générée : $archive_name.zip (${size} Ko, limite 10 Mo)"
