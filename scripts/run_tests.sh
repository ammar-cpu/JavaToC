#!/usr/bin/env bash
# Orakl: svaki program iz tests/valid pokrene na JVM-u i kao preveden C, pa uporedi izlaze.
# Programi iz tests/invalid moraju da budu odbijeni (izlazni kod prevodioca != 0).
set -u
cd "$(dirname "$0")/.."

JAR=target/darmar.jar
OUT=target/test-out
mkdir -p "$OUT"
[ -f "$JAR" ] || { echo "nema $JAR, pokreni: mvn -q package"; exit 2; }

pass=0; fail=0

for f in tests/valid/*.java; do
  name=$(basename "$f" .java)
  expected="tests/valid/$name.expected"
  # ocekivani izlaz pravi Java, ne pisemo ga rucno
  [ -f "$expected" ] || java "$f" > "$expected"

  if java -jar "$JAR" "$f" -o "$OUT/$name.c" 2> "$OUT/$name.err" \
     && gcc -std=c11 -fwrapv -O2 -Iruntime "$OUT/$name.c" runtime/darmar_rt.c -o "$OUT/$name" 2>> "$OUT/$name.err" \
     && "$OUT/$name" > "$OUT/$name.out" 2>> "$OUT/$name.err" \
     && diff -q --strip-trailing-cr "$expected" "$OUT/$name.out" > /dev/null; then
    echo "OK    $f"; pass=$((pass+1))
  else
    echo "PAO   $f  (vidi $OUT/$name.err)"; fail=$((fail+1))
  fi
done

for f in tests/invalid/*.java; do
  [ -e "$f" ] || continue
  if java -jar "$JAR" "$f" -o /dev/null 2> /dev/null; then
    echo "PAO   $f  (prevodilac nije prijavio gresku)"; fail=$((fail+1))
  else
    echo "OK    $f"; pass=$((pass+1))
  fi
done

echo; echo "prosli: $pass, pali: $fail"
[ "$fail" -eq 0 ]
