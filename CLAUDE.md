# Darmar

Prevodilac podskupa Jave u C. Projekat iz Programskih prevodilaca na RAF-u,
rade ga Ammar i Darko. Stack: Java 17, Maven, ANTLR 4.13, gcc.

## Faze

1. **Lekser**: leksička pravila u `src/main/antlr4/rs/raf/darmar/Darmar.g4`.
2. **Parser**: sintaksna pravila u istoj gramatici. ANTLR generiše parser i visitor u `target/`.
3. **AST**: `parser/AstBuilder` (ANTLR visitor) pravi čvorove iz `ast/`.
4. **Semantika u 3 prolaza** (`semantic/`):
   1. klase: skupljanje svih klasa, polja i metoda
   2. hijerarhija: `extends`, ciklusi, override
   3. tipovi: provera izraza i naredbi, opsezi, izbor preopterećene metode
5. **Generisanje C koda** (`codegen/`): name mangling, raspored structova i vtable-ova,
   C generator. Izlaz uključuje `runtime/darmar_rt.h`.

Greške idu kroz `error/CompileError`, u formatu `Ulaz.java:12:5: greska: ...`.

## Komande

    mvn -q package                     # target/darmar.jar, generiše i ANTLR kod
    ./darmar Ulaz.java --tokens        # ispis tokena
    ./darmar Ulaz.java --ast           # ispis AST-a
    ./darmar Ulaz.java [-o izlaz.c]    # prevod u C
    ./darmar Ulaz.java --run           # prevede, pozove gcc i pokrene
    scripts/run_tests.sh               # svi testovi, traži prethodni mvn package

`run_tests.sh` pokreće `tests/valid` (izlaz se poredi sa `.expected`, koji pravi
`java` ako ne postoji) i `tests/invalid` (prevodilac mora da vrati kod različit od 0).
`tests/lexer` se ne pokreće automatski, proverava se ručno sa `--tokens`.

## Specifikacija

`docs/jezik.md` je specifikacija jezika. Ponašanje se uvek poklapa sa Javom: svaki
ispravan Darmar program je ispravan Java program i daje isti izlaz kao na JVM-u.
Kad specifikacija nešto ne pokriva, važi ono što radi Java. Ako se kod i
specifikacija ne slažu, ukaži na to umesto da sam biraš.

## Pravila rada

- Gramatiku, AST, semantiku i generator pišemo Darko i ja. Ti objašnjavaš,
  pregledaš i pomažeš oko grešaka.
- Ne piši ceo fajl ili ceo modul umesto nas. Možeš da daš primer za jedno pravilo
  ili jednu metodu kad te pitam.
- Kad nađeš bag, objasni uzrok i predloži ispravku, pa sačekaj da je ja unesem
  ili da ti kažem da je uneseš.
- Infrastruktura (build, skripte, testovi, runtime) ne potpada pod ova ograničenja.
- Ako nije jasno da li nešto spada u infrastrukturu, pitaj.

## Komentari

Komentar se piše samo kad nešto nije očigledno iz koda; ne dodaje se po svaku cenu.
Stil je kao u `ast/` i `semantic/` (ovo važi umesto pravila o engleskim komentarima):

- srpski latinicom, bez dijakritika: `// null ako nema inicijalizatora`
- kratki komentari na kraju reda, malim slovom, bez tačke, poravnati sa susednim
- objašnjavaju značenje `null`, ko popunjava polje ili zašto nešto radi:
  `// Type se poredi sa ==, pa equals radi`
- grupe polja se odvajaju oznakom: `// sintaksa`, `// popunjava semantika`
- Javadoc i komentar iznad klase su retki, jedna rečenica sa velikim slovom i tačkom
- `// TODO: ...` za ono što fali; u C fajlovima `/* ... */`, u skriptama `# ...`
