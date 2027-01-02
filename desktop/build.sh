#!/bin/bash
# Compila DUAL Draw para PC: la capa de compatibilidad (desktop/src) + el código de la app de Android que se
# comparte tal cual. Deja desktop/build/jar/dualdraw.jar (ejecutable con: java -jar dualdraw.jar).
set -e
cd "$(dirname "$0")/.."
SHARED="Aero CardTheme ColorWheel DrawDoc DualDrawActivity Glass Hub Knob Link Net Ui Vincular"
rm -rf desktop/build
mkdir -p desktop/build/classes/drawable desktop/build/classes/fonts desktop/build/classes/licencias desktop/build/gen/cl/dualdraw desktop/build/jar
# los íconos de res/drawable: R.java con un número por ícono, y los XML adentro del programa
cp app/src/main/res/drawable/ico_*.xml desktop/build/classes/drawable/
cp app/src/main/assets/fonts/* desktop/build/classes/fonts/
cp app/src/main/assets/licencias/* desktop/build/classes/licencias/
R=desktop/build/gen/cl/dualdraw/R.java
{
  echo "package cl.dualdraw;"
  echo "public final class R {"
  echo "    public static final class drawable {"
  n=2130706432   # 0x7f000000: como los de Android (los mayores son íconos de res/drawable)
  NAMES=""
  for f in app/src/main/res/drawable/ico_*.xml; do
    n=$((n + 1)); b=$(basename "$f" .xml); NAMES="$NAMES\"$b\", "
    echo "        public static final int $b = $n;"
  done
  echo "    }"
  echo "    /** El nombre del ícono número 0x7f000001, 0x7f000002… */"
  echo "    public static final String[] DRAWABLES = {$NAMES};"
  echo "}"
} > $R
FILES="$R $(find desktop/src -name '*.java' | sort)"
for f in $SHARED; do FILES="$FILES app/src/main/java/cl/dualdraw/$f.java"; done
javac -encoding UTF-8 -nowarn --release 21 --enable-preview -d desktop/build/classes $FILES
printf "Main-Class: cl.dualdraw.DesktopMain\n" > desktop/build/manifest.txt
jar cfm desktop/build/jar/dualdraw.jar desktop/build/manifest.txt -C desktop/build/classes .
# ícono de Windows
java -Djava.awt.headless=true -cp desktop/build/classes cl.dualdraw.Icon desktop/build/dd.ico
echo "Listo: desktop/build/jar/dualdraw.jar"
