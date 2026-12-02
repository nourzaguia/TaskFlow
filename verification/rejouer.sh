#!/usr/bin/env bash
set -euo pipefail

# Rejoue les scénarios et compare leurs sorties à celles de la version v1.0.0.
# L'option --references est réservée à la génération des références avec le code v1.0.0.

racine=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd "$racine"

# Maven compile les sources et copie logback.xml dans target/classes.
./mvnw -q compile dependency:build-classpath \
    -DincludeScope=runtime \
    -Dmdep.outputFile=target/verification-classpath.txt

classes="$racine/target/classes"
separateur=":"

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        classes=$(cygpath -am "$classes")
        separateur=";"
        ;;
esac

dependances=$(tr -d '\r\n' < target/verification-classpath.txt)
classpath="${classes}${separateur}${dependances}"

# Chaque scénario travaille sur ses propres données, dans un dossier temporaire.
temporaire=$(mktemp -d)
trap 'rm -rf -- "$temporaire"' EXIT
resultat=0

for scenario in "$racine"/verification/scenarios/*.txt; do
    nom=${scenario##*/}
    dossier="$temporaire/${nom%.txt}"
    mkdir -p "$dossier/data"

    case "$nom" in
        03-*|04-*|05-*|06-*|07-*|10-*)
            cp "$racine/verification/donnees/taches-v1.tsv" "$dossier/data/taches.tsv"
            ;;
        08-*)
            cp "$racine/verification/donnees/taches-mal-forme.tsv" "$dossier/data/taches.tsv"
            ;;
    esac

    echo "=== $nom"
    if ! (cd "$dossier" && java -Dstdout.encoding=UTF-8 -cp "$classpath" Main) \
        < "$scenario" > "$dossier/sortie.txt"; then
        echo "Échec de l'exécution du scénario $nom." >&2
        resultat=1
        continue
    fi

    reference="$racine/verification/references/$nom"
    if [[ "${1:-}" == "--references" ]]; then
        cp "$dossier/sortie.txt" "$reference"
    elif ! diff --strip-trailing-cr "$reference" "$dossier/sortie.txt"; then
        resultat=1
    fi
done

exit "$resultat"