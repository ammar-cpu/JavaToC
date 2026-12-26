#!/usr/bin/env bash
# Merenje: svaki program iz tests/bench pokrene na JVM-u i kao preveden C, pa uporedi
# vreme izvrsavanja, najvecu zauzetu memoriju i velicinu prevedenog programa.
#
# Upotreba:  scripts/bench.sh [program.java ...]
#   bez argumenata meri sve iz tests/bench/
#   PONAVLJANJA=5 scripts/bench.sh    broj pokretanja po programu (podrazumevano 3)
#
# Vreme i memoriju meri GNU time (/usr/bin/time): proteklo vreme i najveci RSS.
# Za svaki program se uzima medijana od PONAVLJANJA pokretanja.
# Velicina: JVM - zbir .class fajlova, C - izvrsni fajl posle gcc -O2.
# Vreme JVM-a ukljucuje pokretanje JVM-a i JIT, kao kad korisnik pokrene program.
# Radi na Linuxu (i WSL-u); na macOS-u /usr/bin/time nema iste opcije.
set -u
cd "$(dirname "$0")/.."

PONAVLJANJA=${PONAVLJANJA:-3}
DARMAR=${DARMAR:-./darmar}          # prevodilac; moze da se zameni drugim, npr. za probu
OUT=target/bench
TIME=/usr/bin/time

[ -x "$TIME" ] || { echo "nema $TIME (GNU time), instaliraj: sudo apt install time"; exit 2; }
"$TIME" -f "%e %M" true 2> /dev/null || { echo "$TIME nije GNU time"; exit 2; }

if [ $# -gt 0 ]; then
  programi=("$@")
else
  programi=(tests/bench/*.java)
fi

rm -rf "$OUT"
mkdir -p "$OUT"
CSV="$OUT/rezultati.csv"
echo "program,jvm_s,jvm_kb,jvm_bajtova,c_s,c_kb,c_bajtova,isti_izlaz" > "$CSV"

# medijana brojeva iz fajla (jedan po redu)
medijana() {
  sort -g "$1" | awk '{ a[NR] = $1 } END { if (NR == 0) print "-"; else print a[int((NR + 1) / 2)] }'
}

# meri NAZIV KOMANDA...: pokrene je PONAVLJANJA puta, izlaz prvog pokretanja cuva u $OUT/NAZIV.out,
# a medijane vremena (s) i memorije (KB) upisuje u promenljive VREME i MEMORIJA
meri() {
  local naziv=$1; shift
  : > "$OUT/$naziv.vremena"; : > "$OUT/$naziv.memorija"
  VREME=-; MEMORIJA=-
  for ((k = 1; k <= PONAVLJANJA; k++)); do
    if ! "$TIME" -f "%e %M" -o "$OUT/$naziv.time" "$@" > "$OUT/$naziv.tmp" 2>> "$OUT/$naziv.err"; then
      echo "  $naziv: program nije uspesno zavrsen (vidi $OUT/$naziv.err)"
      return 1
    fi
    [ "$k" -eq 1 ] && mv "$OUT/$naziv.tmp" "$OUT/$naziv.out"
    tail -n 1 "$OUT/$naziv.time" | awk -v v="$OUT/$naziv.vremena" -v m="$OUT/$naziv.memorija" \
      '{ print $1 >> v; print $2 >> m }'
  done
  VREME=$(medijana "$OUT/$naziv.vremena")
  MEMORIJA=$(medijana "$OUT/$naziv.memorija")
}

printf "%-24s %9s %10s %11s %9s %10s %11s  %s\n" \
  "program" "JVM s" "JVM MB" "JVM bajtova" "C s" "C MB" "C bajtova" "isti izlaz"

for f in "${programi[@]}"; do
  ime=$(basename "$f" .java)
  klasa=$(grep -m1 -oE '^class [A-Za-z_][A-Za-z_0-9]*' "$f" | cut -d' ' -f2)

  # --- JVM ---
  jvm_s=-; jvm_kb=-; jvm_vel=-
  mkdir -p "$OUT/jvm/$ime"
  if javac -d "$OUT/jvm/$ime" "$f" 2> "$OUT/$ime.jvm.err"; then
    jvm_vel=$(cat "$OUT/jvm/$ime"/*.class | wc -c | tr -d ' ')
    if meri "$ime.jvm" java -cp "$OUT/jvm/$ime" "$klasa"; then
      jvm_s=$VREME; jvm_kb=$MEMORIJA
    fi
  else
    echo "  $ime: javac nije preveo program (vidi $OUT/$ime.jvm.err)"
  fi

  # --- C ---
  c_s=-; c_kb=-; c_vel=-
  mkdir -p "$OUT/c"
  if "$DARMAR" "$f" -o "$OUT/c/$ime.c" 2> "$OUT/$ime.c.err" \
     && gcc -std=c11 -fwrapv -O2 -Iruntime "$OUT/c/$ime.c" runtime/darmar_rt.c \
            -o "$OUT/c/$ime" -lm 2>> "$OUT/$ime.c.err"; then
    c_vel=$(wc -c < "$OUT/c/$ime" | tr -d ' ')
    if meri "$ime.c" "$OUT/c/$ime"; then
      c_s=$VREME; c_kb=$MEMORIJA
    fi
  else
    echo "  $ime: prevodjenje u C nije uspelo (vidi $OUT/$ime.c.err)"
  fi

  # merenje ima smisla samo ako oba programa racunaju isto
  isti=-
  if [ -f "$OUT/$ime.jvm.out" ] && [ -f "$OUT/$ime.c.out" ]; then
    if diff -q --strip-trailing-cr "$OUT/$ime.jvm.out" "$OUT/$ime.c.out" > /dev/null; then isti=da; else isti=NE; fi
  fi

  mb() { [ "$1" = - ] && echo - || awk -v k="$1" 'BEGIN { printf "%.1f", k / 1024 }'; }
  printf "%-24s %9s %10s %11s %9s %10s %11s  %s\n" \
    "$ime" "$jvm_s" "$(mb "$jvm_kb")" "$jvm_vel" "$c_s" "$(mb "$c_kb")" "$c_vel" "$isti"
  echo "$ime,$jvm_s,$jvm_kb,$jvm_vel,$c_s,$c_kb,$c_vel,$isti" >> "$CSV"

  if [ "$isti" = NE ]; then
    echo "  $ime: izlazi se razlikuju: diff $OUT/$ime.jvm.out $OUT/$ime.c.out"
  fi
done

echo
echo "medijana od $PONAVLJANJA pokretanja; rezultati i u $CSV"