# Darmar

Prevodilac podskupa Jave u C. Projekat iz Programskih prevodilaca, RAF.

Ammar Crnisanin (RN 87/2025), Darko Kulić (RN 77/2025)

## Build i pokretanje

    mvn -q package                     # pravi target/darmar.jar
    ./darmar Ulaz.java                 # pravi Ulaz.c
    ./darmar Ulaz.java -o izlaz.c
    ./darmar Ulaz.java --tokens        # ispis tokena
    ./darmar Ulaz.java --ast           # ispis AST-a
    ./darmar Ulaz.java --run           # prevede, pozove gcc i pokrene

    scripts/run_tests.sh               # poredi izlaz sa JVM-om za sve testove

Potrebno: JDK 17+, Maven, gcc.

## Struktura

    src/main/antlr4/.../Darmar.g4   gramatika
    src/main/java/rs/raf/darmar/
      Main.java                     komandna linija
      ast/                          AST klase
      parser/                       AstBuilder (ANTLR visitor -> AST)
      semantic/                     3 prolaza: klase, hijerarhija, tipovi
      codegen/                      name mangling, raspored structova i vtable-ova, C generator
      error/                        greske sa linijom i kolonom
    runtime/                        darmar_rt.h/.c, ukljucuje se u svaki izlaz
    tests/valid/                    ispravni programi (+ .expected iz Jave)
    tests/invalid/                  programi koje prevodilac mora da odbije
    tests/bench/                    veci programi za merenje
    docs/jezik.md                   opis podskupa i EBNF
    docs/rucni-prevodi/             rucno prevedeni C primeri
    paper/                          rad
