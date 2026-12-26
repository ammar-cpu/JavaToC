# Darmar: podskup Jave

Ulaz u Darmar je jedan `.java` fajl napisan u podskupu Jave. Važi jedno osnovno pravilo:
**svaki ispravan Darmar program je ispravan Java program i daje isti izlaz kao na JVM-u.**
Zato se ponašanje jezika nigde ne izmišlja. Kad nešto nije jasno, važi ono što radi Java.

## Podržano

**Struktura programa**
- jedan fajl sa jednom ili više klasa
- tačno jedna klasa ima `public static void main(String[] args)`; `args` se ne koristi
- klasa sa `main` je prva u fajlu i nema modifikator `public`

**Tipovi**
- primitivni: `int`, `double`, `boolean`
- `void` kao povratni tip
- reference na klase iz programa

**Naredbe**
- deklaracija lokalne promenljive, sa inicijalizacijom ili bez nje
- dodela `=`, kao i `+=`, `-=`, `++`, `--` kao naredbe
- `if` / `else`, `while`, `for`
- `break` i `continue` bez labela
- `return`, blok `{ ... }`, poziv metode kao naredba

**Izrazi**
- aritmetika `+ - * / %`, unarni minus
- poređenja `== != < <= > >=`
- logički operatori `&& || !`, sa kratkim spajanjem
- zagrade, kast `(int)` i `(double)`
- `new`, `this`, `null`, pristup polju, poziv metode

**Objektno-orijentisano**
- klase sa poljima, konstruktorima, instance i statičkim metodama
- modifikatori `public`, `private`, `static`
- jednostruko nasleđivanje (`extends`)
- redefinisanje (override) i preopterećivanje (overloading) metoda i konstruktora
- `super(...)` u konstruktoru, `super.metoda(...)`
- implicitni upcast, poređenje referenci sa `==` i `!=`

**Ispis**
- `System.out.print(...)` i `System.out.println(...)`
- `String` postoji samo kao argument ispisa, uključujući spajanje sa `+`:
  `System.out.println("Povrsina: " + p + ", ok: " + ok);`

## Nije podržano

- generici, izuzeci (`try`, `catch`, `throw`), lambde
- interfejsi, apstraktne klase, unutrašnje i anonimne klase
- nizovi
- paketi, `import`, više fajlova, niti
- `String` promenljive, polja i parametri; `char`, `long`, `float`, `byte`, `short`
- bitski operatori i pomeranje, `switch`, ternarni operator `?:`
- `instanceof` i kast između klasa
- klasa `Object` i njene metode (`toString`, `equals`, ...)
- statička polja
- standardna biblioteka, osim ispisa
- oslobađanje memorije: objekti se nikad ne brišu
- kovarijantni povratni tip: metoda koja redefiniše metodu roditelja mora da vraća
  isti tip, a ne potklasu
- sakrivanje statičkih metoda: statička metoda ne sme da ima isti potpis kao metoda
  roditelja, ni kad je i ta metoda statička
- spajanje stringa sa referencom ili sa `null` u ispisu, npr. `"a" + obj`, jer
  `toString` nije podržan

Proširenja koja razmatramo ako ostane vremena, ovim redom: `abstract` klase,
statička polja, `instanceof` i kast između klasa, nizovi, interfejsi, Boehm GC.

## Odluke o ponašanju

- `int` je 32-bitni i pri prekoračenju se prelama, kao u Javi.
  Generisani C koristi `int32_t` i prevodi se sa `-fwrapv`.
  Isto važi za `Integer.MIN_VALUE / -1`, koje daje `Integer.MIN_VALUE`, i `% -1`,
  koje daje `0`; u C-u je to nedefinisano, pa `/` i `%` nad `int` idu preko runtime-a.
- `double` se ispisuje u Javinom formatu (`1.0`, `0.1`), a ne kao `printf("%f")`.
- Operandi se izračunavaju sleva nadesno, kao u Javi. U C-u redosled nije definisan,
  pa generator mora da ga očuva kad operandi imaju bočne efekte, npr. `f() + g()`.
- Greške u izvršavanju se ne obrađuju: deljenje nulom, poziv metode nad `null`
  i kast `double` u `int` van opsega. Test programi ih izbegavaju.
- Memorija se ne oslobađa. Ovo je opisano kao ograničenje u radu.

## Leksika

**Ključne reči**

    class extends public private static void int double boolean
    if else while for break continue return new this super null true false

Ostale ključne reči Jave nisu podržane, i program koji ih koristi parser odbija.
`String`, `System`, `out`, `print` i `println` nisu ključne reči nego obični
identifikatori. Semantička analiza prepoznaje `System.out.print(ln)` kao poseban slučaj.

**Identifikatori**: slovo ili `_`, pa nula ili više slova, cifara i `_`.

**Literali**
- ceo broj: niz decimalnih cifara, npr. `0`, `42`
- decimalni broj: cifre, tačka, cifre, npr. `3.14`, `0.5`
- logički: `true`, `false`
- string: tekst u dvostrukim navodnicima, sa escape sekvencama `\n \t \" \\`

**Operatori**

    + - * / %   = += -= ++ --   == != < <= > >=   && || !

**Separatori**

    ( ) { } [ ] ; , .

`[` i `]` se koriste samo u potpisu `main(String[] args)`.

**Komentari**: `// do kraja reda` i `/* blok */`. Razmaci i komentari se preskaču.

## Sintaksa (EBNF)

Notacija: `[ x ]` znači nula ili jedan put, `{ x }` nula ili više puta, `|` izbor.

    program      = klasa { klasa } ;
    klasa        = "class" IDENT [ "extends" IDENT ] "{" { clan } "}" ;
    clan         = main | polje | konstruktor | metoda ;
    modifikatori = { "public" | "private" | "static" } ;

    polje        = modifikatori tip IDENT [ "=" izraz ] ";" ;
    konstruktor  = modifikatori IDENT "(" [ parametri ] ")" blok ;
    metoda       = modifikatori ( tip | "void" ) IDENT "(" [ parametri ] ")" blok ;
    parametri    = parametar { "," parametar } ;
    parametar    = tip IDENT ;
    tip          = "int" | "double" | "boolean" | IDENT ;

    blok         = "{" { naredba } "}" ;

    naredba      = blok
                 | tip IDENT [ "=" izraz ] ";"
                 | prosta ";"
                 | "if" "(" izraz ")" naredba [ "else" naredba ]
                 | "while" "(" izraz ")" naredba
                 | "for" "(" [ forInit ] ";" [ izraz ] ";" [ prosta ] ")" naredba
                 | "break" ";" | "continue" ";"
                 | "return" [ izraz ] ";"
                 | "super" "(" [ argumenti ] ")" ";" ;
    prosta       = cilj ( "=" | "+=" | "-=" ) izraz
                 | cilj ( "++" | "--" )
                 | poziv
                 | "new" IDENT "(" [ argumenti ] ")" ;
    forInit      = tip IDENT "=" izraz | prosta ;
    cilj         = IDENT | postfiks "." IDENT ;

    izraz        = ili ;
    ili          = i { "||" i } ;
    i            = jednakost { "&&" jednakost } ;
    jednakost    = poredjenje { ( "==" | "!=" ) poredjenje } ;
    poredjenje   = sabiranje { ( "<" | "<=" | ">" | ">=" ) sabiranje } ;
    sabiranje    = mnozenje { ( "+" | "-" ) mnozenje } ;
    mnozenje     = unarni { ( "*" | "/" | "%" ) unarni } ;
    unarni       = ( "-" | "!" ) unarni | "(" ( "int" | "double" ) ")" unarni | postfiks ;
    postfiks     = primarni { "." IDENT [ "(" [ argumenti ] ")" ] } ;
    primarni     = INT | DOUBLE | STRING | "true" | "false" | "null" | "this"
                 | IDENT [ "(" [ argumenti ] ")" ]
                 | "super" "." IDENT "(" [ argumenti ] ")"
                 | "new" IDENT "(" [ argumenti ] ")"
                 | "(" izraz ")" ;
    poziv        = postfiks ;   (* semantika proverava da se zavrsava pozivom *)
    argumenti    = izraz { "," izraz } ;

    main         = "public" "static" "void" "main" "(" "String" "[" "]" IDENT ")" blok ;

**Prioritet operatora**, od najjačeg ka najslabijem:

| Nivo | Operatori | Asocijativnost |
|---|---|---|
| 1 | `.` pristup, poziv, `new`, zagrade | leva |
| 2 | unarni `-` i `!`, kast | desna |
| 3 | `* / %` | leva |
| 4 | `+ -` | leva |
| 5 | `< <= > >=` | leva |
| 6 | `== !=` | leva |
| 7 | `&&` | leva |
| 8 | `\|\|` | leva |

Dodela (`=`, `+=`, `-=`) i `++` / `--` su naredbe, a ne izrazi.
Zato `x = y = 0` i `a[i++]` nisu dozvoljeni.

## Semantička pravila

**Imena i opsezi**
- Klase se vide u celom programu, pa klasa sme da se koristi pre nego što je deklarisana.
- Lokalna promenljiva važi od deklaracije do kraja bloka u kome je deklarisana.
- U istom opsegu ne sme dva puta isto ime, a lokalna promenljiva ne sme da sakrije parametar.
- Ime se traži redom: lokalne promenljive i parametri, pa polja klase i njenih predaka.

**Klase i nasleđivanje**
- Klasa iz `extends` mora da postoji, a nasleđivanje ne sme da bude ciklično.
- Dve klase ne smeju imati isto ime, a polje u istoj klasi ne sme biti deklarisano dvaput.

**Metode**
- Metode u istoj klasi mogu imati isto ime samo ako im se razlikuju tipovi parametara.
- Override: metoda deteta sa istim imenom i tipovima parametara kao metoda roditelja
  mora imati isti povratni tip, i obe moraju biti instance metode (ni jedna ni druga nije `static`).
  Dete ne sme da suzi pristup: `public` metoda roditelja ostaje `public` u detetu.
  Ovo ne važi kad je metoda roditelja `private`: ona se ne nasleđuje, pa to nije override.
- `private` polja i metode se koriste samo unutar svoje klase.
- Statička metoda ne sme da koristi `this`, `super`, instance polja ni instance metode
  bez eksplicitnog objekta.
- Metoda koja nije `void` mora da vrati vrednost. Proveravamo pojednostavljenu verziju:
  poslednja naredba tela je `return`, ili `if`/`else` u kome obe grane vraćaju vrednost.

**Izbor metode pri preopterećivanju**
1. Skupe se metode sa datim imenom i brojem argumenata iz klase i njenih predaka.
2. Ostaju one kod kojih se svaki argument može dodeliti parametru
   (isti tip, `int` u `double`, potklasa u nadklasu, `null` u referencu).
3. Bira se najspecifičnija: ona čiji se parametri mogu dodeliti parametrima svih ostalih.
4. Ako takve nema, poziv je dvosmislen i prijavljuje se greška.

**Konstruktori**
- Klasa bez konstruktora dobija podrazumevani konstruktor bez parametara.
- `super(...)` sme da bude samo prva naredba konstruktora.
  Ako ga nema, podrazumeva se `super()`, pa roditelj mora imati konstruktor bez parametara.
- Redosled pri `new`: konstruktor roditelja, pa inicijalizatori polja, pa telo konstruktora.

**Tipovi i konverzije**
- `int` se implicitno pretvara u `double`. Obrnuto ide samo kastom `(int)`.
- Referenca na potklasu se implicitno pretvara u referencu na nadklasu.
- `null` se može dodeliti bilo kojoj referenci, ali ne primitivnom tipu.
- `+ - * /` rade nad `int` i `double`. Ako je bar jedan operand `double`, rezultat je `double`.
- `%` radi samo nad `int`.
- Uslovi u `if`, `while` i `for` moraju biti tipa `boolean`, za razliku od C-a.
- `&&`, `||` i `!` rade samo nad `boolean`.
- `==` i `!=` nad referencama dozvoljeni su samo kad je jedna klasa potklasa druge ili je jedan operand `null`.
- Spajanje sa `String`-om sme samo direktno u argumentu ispisa.