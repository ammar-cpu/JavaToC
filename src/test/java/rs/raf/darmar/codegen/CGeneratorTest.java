package rs.raf.darmar.codegen;

import org.junit.jupiter.api.Test;
import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.FieldInfo;
import rs.raf.darmar.semantic.MethodInfo;
import rs.raf.darmar.semantic.Type;
import rs.raf.darmar.semantic.VarInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

// AST se pravi rucno i popunjava kao sto bi semantika, dok parser ne bude gotov
class CGeneratorTest {

    @Test
    void ispis01() throws Exception {
        // class Ispis { public static void main(String[] args) { System.out.println(1 + 2); } }
        IntLit jedan = new IntLit(3, 28, 1);
        IntLit dva = new IntLit(3, 32, 2);
        Binary zbir = new Binary(3, 30, "+", jedan, dva);
        MethodCall println = new MethodCall(3, 9,
                new FieldAccess(3, 9, new Name(3, 9, "System"), "out"),
                false, "println", List.of(zbir));
        Block telo = new Block(2, 44, List.of(new ExprStmt(3, 9, println)));
        Param args = new Param(2, 29, new TypeNode(2, 29, "String[]"), "args");
        MethodDecl main = new MethodDecl(2, 5, EnumSet.of(Modifier.PUBLIC, Modifier.STATIC),
                new TypeNode(2, 19, "void"), "main", List.of(args), telo);
        ClassDecl ispis = new ClassDecl(1, 1, "Ispis", null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of(main)));
        Program program = new Program(1, 1, "01_ispis.java", List.of(ispis));

        // popunjava semantika
        ClassInfo ispisInfo = new ClassInfo("Ispis", ispis);
        ispis.info = ispisInfo;
        main.info = new MethodInfo("main", ispisInfo, List.of(), Type.VOID, true, false, false, main);
        ispisInfo.methods.add(main.info);
        jedan.type = Type.INT;
        dva.type = Type.INT;
        zbir.type = Type.INT;
        println.kind = MethodCall.Kind.PRINTLN;
        println.type = Type.VOID;

        String c = new CGenerator().generate(program);
        assertEquals(Files.readString(Path.of("tests/valid/01_ispis.expected")), pokreni(c));
    }

    // ---------- grupa 1: promenljive, literali, dodela ----------

    @Test
    void promenljivaInt() throws Exception {
        // int x = 5; System.out.println(x);
        VarInfo x = lokalna("x", Type.INT);
        assertEquals("5\n", izvrsi(
                dekl(x, ceo(5)),
                println(ime(x))));
    }

    @Test
    void promenljivaBezInicijalizacije() throws Exception {
        // int c; c = 10; c += 5; c -= 3; System.out.println(c);
        VarInfo c = lokalna("c", Type.INT);
        assertEquals("12\n", izvrsi(
                dekl(c, null),
                dodela(ime(c), "=", ceo(10)),
                dodela(ime(c), "+=", ceo(5)),
                dodela(ime(c), "-=", ceo(3)),
                println(ime(c))));
    }

    @Test
    void inkrementIDekrement() throws Exception {
        // int i = 0; i++; i++; i--; System.out.println(i);
        VarInfo i = lokalna("i", Type.INT);
        assertEquals("1\n", izvrsi(
                dekl(i, ceo(0)),
                incDec(ime(i), "++"),
                incDec(ime(i), "++"),
                incDec(ime(i), "--"),
                println(ime(i))));
    }

    @Test
    void prekoracenjeInt() throws Exception {
        // int max = 2147483647; max++; System.out.println(max);
        VarInfo max = lokalna("max", Type.INT);
        assertEquals("-2147483648\n", izvrsi(
                dekl(max, ceo(2147483647)),
                incDec(ime(max), "++"),
                println(ime(max))));
    }

    @Test
    void doubleLiteral() throws Exception {
        // double d = 2.5; System.out.println(d); System.out.println(0.1 + 0.2);
        VarInfo d = lokalna("d", Type.DOUBLE);
        assertEquals("2.5\n0.30000000000000004\n", izvrsi(
                dekl(d, realan(2.5)),
                println(ime(d)),
                println(bin("+", realan(0.1), realan(0.2), Type.DOUBLE))));
    }

    @Test
    void booleanINegacija() throws Exception {
        // boolean b = true; System.out.println(b); System.out.println(!b);
        VarInfo b = lokalna("b", Type.BOOLEAN);
        assertEquals("true\nfalse\n", izvrsi(
                dekl(b, logicki(true)),
                println(ime(b)),
                println(unarni("!", ime(b), Type.BOOLEAN))));
    }

    @Test
    void unarniMinus() throws Exception {
        // int a = 17; System.out.println(-a / 5);
        VarInfo a = lokalna("a", Type.INT);
        assertEquals("-3\n", izvrsi(
                dekl(a, ceo(17)),
                println(bin("/", unarni("-", ime(a), Type.INT), ceo(5), Type.INT))));
    }

    @Test
    void implicitnaKonverzija() throws Exception {
        // int a = 17; double y = a; System.out.println(y); System.out.println(a / 2.0);
        // semantika upisuje implicitTo = double na a u oba slucaja
        VarInfo a = lokalna("a", Type.INT);
        VarInfo y = lokalna("y", Type.DOUBLE);
        assertEquals("17.0\n8.5\n", izvrsi(
                dekl(a, ceo(17)),
                dekl(y, uDouble(ime(a))),
                println(ime(y)),
                println(bin("/", uDouble(ime(a)), realan(2.0), Type.DOUBLE))));
    }

    @Test
    void kast() throws Exception {
        // System.out.println((int) 3.99); System.out.println((int) -3.99);
        assertEquals("3\n-3\n", izvrsi(
                println(kastUInt(realan(3.99))),
                println(kastUInt(unarni("-", realan(3.99), Type.DOUBLE)))));
    }

    @Test
    void stringSaEscapeom() throws Exception {
        // System.out.print("a = "); System.out.println("tab\t, \"navodnici\" i \\");
        assertEquals("a = tab\t, \"navodnici\" i \\\n", izvrsi(
                print(tekst("a = ")),
                println(tekst("tab\t, \"navodnici\" i \\"))));
    }

    // ---------- grupa 2: if, while, for, break, continue ----------

    @Test
    void ifElse() throws Exception {
        // int n = 7; if (n % 2 == 0) println("paran"); else println("neparan");
        VarInfo n = lokalna("n", Type.INT);
        assertEquals("neparan\n", izvrsi(
                dekl(n, ceo(7)),
                new IfStmt(1, 1, bin("==", bin("%", ime(n), ceo(2), Type.INT), ceo(0), Type.BOOLEAN),
                        println(tekst("paran")), println(tekst("neparan")))));
    }

    @Test
    void elseIf() throws Exception {
        // if (n > 10) println("veliki"); else if (n > 5) println("srednji"); else println("mali");
        VarInfo n = lokalna("n", Type.INT);
        assertEquals("srednji\n", izvrsi(
                dekl(n, ceo(7)),
                new IfStmt(1, 1, bin(">", ime(n), ceo(10), Type.BOOLEAN), println(tekst("veliki")),
                        new IfStmt(1, 1, bin(">", ime(n), ceo(5), Type.BOOLEAN), println(tekst("srednji")),
                                println(tekst("mali"))))));
    }

    @Test
    void whilePetlja() throws Exception {
        // int i = 0; int suma = 0; while (i < 10) { suma += i; i++; } println(suma);
        VarInfo i = lokalna("i", Type.INT);
        VarInfo suma = lokalna("suma", Type.INT);
        assertEquals("45\n", izvrsi(
                dekl(i, ceo(0)),
                dekl(suma, ceo(0)),
                new WhileStmt(1, 1, bin("<", ime(i), ceo(10), Type.BOOLEAN), blok(
                        dodela(ime(suma), "+=", ime(i)),
                        incDec(ime(i), "++"))),
                println(ime(suma))));
    }

    @Test
    void forPetlja() throws Exception {
        // for (int j = 0; j < 5; j++) { print(j); print(" "); } println();
        VarInfo j = lokalna("j", Type.INT);
        assertEquals("0 1 2 3 4 \n", izvrsi(
                new ForStmt(1, 1, dekl(j, ceo(0)), bin("<", ime(j), ceo(5), Type.BOOLEAN), incDec(ime(j), "++"),
                        blok(print(ime(j)), print(tekst(" ")))),
                println(null)));
    }

    @Test
    void breakIContinue() throws Exception {
        // int k = 0; for (; k < 100; k++) { if (k == 3) continue; if (k == 6) break; print(k); } println(); println(k);
        VarInfo k = lokalna("k", Type.INT);
        assertEquals("01245\n6\n", izvrsi(
                dekl(k, ceo(0)),
                new ForStmt(1, 1, null, bin("<", ime(k), ceo(100), Type.BOOLEAN), incDec(ime(k), "++"), blok(
                        new IfStmt(1, 1, bin("==", ime(k), ceo(3), Type.BOOLEAN), new ContinueStmt(1, 1), null),
                        new IfStmt(1, 1, bin("==", ime(k), ceo(6), Type.BOOLEAN), new BreakStmt(1, 1), null),
                        print(ime(k)))),
                println(null),
                println(ime(k))));
    }

    @Test
    void whileTrueSaBreak() throws Exception {
        // int x = 0; while (true) { x += 7; if (x > 30) break; } println(x);
        VarInfo x = lokalna("x", Type.INT);
        assertEquals("35\n", izvrsi(
                dekl(x, ceo(0)),
                new WhileStmt(1, 1, logicki(true), blok(
                        dodela(ime(x), "+=", ceo(7)),
                        new IfStmt(1, 1, bin(">", ime(x), ceo(30), Type.BOOLEAN), new BreakStmt(1, 1), null))),
                println(ime(x))));
    }

    @Test
    void kratkoSpajanje() throws Exception {
        // int z = 0; if (z != 0 && 10 / z == 1) println("ne sme"); if (z == 0 || 10 / z == 1) println("ili");
        // bez kratkog spajanja program bi pao na deljenju nulom
        VarInfo z = lokalna("z", Type.INT);
        assertEquals("ili\n", izvrsi(
                dekl(z, ceo(0)),
                new IfStmt(1, 1, bin("&&", bin("!=", ime(z), ceo(0), Type.BOOLEAN),
                        bin("==", bin("/", ceo(10), ime(z), Type.INT), ceo(1), Type.BOOLEAN), Type.BOOLEAN),
                        println(tekst("ne sme")), null),
                new IfStmt(1, 1, bin("||", bin("==", ime(z), ceo(0), Type.BOOLEAN),
                        bin("==", bin("/", ceo(10), ime(z), Type.INT), ceo(1), Type.BOOLEAN), Type.BOOLEAN),
                        println(tekst("ili")), null)));
    }

    // ---------- grupa 3: staticke metode ----------

    @Test
    void rekurzija() throws Exception {
        // static int faktorijel(int n) { if (n <= 1) return 1; return n * faktorijel(n - 1); }
        // main: println(faktorijel(10));
        ClassInfo k = klasaInfo("Staticke");
        VarInfo n = parametar("n", Type.INT);
        MethodDecl fakt = metoda(k, "faktorijel", Type.INT, List.of(n));
        fakt.body.stmts.add(new IfStmt(1, 1, bin("<=", ime(n), ceo(1), Type.BOOLEAN), vrati(ceo(1)), null));
        fakt.body.stmts.add(vrati(bin("*", ime(n), poziv(fakt, bin("-", ime(n), ceo(1), Type.INT)), Type.INT)));
        MethodDecl main = mainMetoda(k, println(poziv(fakt, ceo(10))));
        assertEquals("3628800\n", izvrsiProgram(klasa(k, main, fakt)));
    }

    @Test
    void voidMetodaIReturnIzPetlje() throws Exception {
        // static void pozdrav(int puta) { for (int i = 0; i < puta; i++) { if (i == 2) return; println("zdravo " + i); } }
        ClassInfo k = klasaInfo("Staticke");
        VarInfo puta = parametar("puta", Type.INT);
        VarInfo i = lokalna("i", Type.INT);
        MethodDecl pozdrav = metoda(k, "pozdrav", Type.VOID, List.of(puta));
        pozdrav.body.stmts.add(new ForStmt(1, 1, dekl(i, ceo(0)), bin("<", ime(i), ime(puta), Type.BOOLEAN),
                incDec(ime(i), "++"), blok(
                new IfStmt(1, 1, bin("==", ime(i), ceo(2), Type.BOOLEAN), vrati(null), null),
                println(spoj(tekst("zdravo "), ime(i))))));
        MethodDecl main = mainMetoda(k, new ExprStmt(1, 1, poziv(pozdrav, ceo(3))));
        assertEquals("zdravo 0\nzdravo 1\n", izvrsiProgram(klasa(k, main, pozdrav)));
    }

    @Test
    void povratniDoubleIImplicitnaKonverzija() throws Exception {
        // static double prosek(int a, int b) { return (a + b) / 2.0; }   main: println(prosek(1, 2));
        ClassInfo k = klasaInfo("Staticke");
        VarInfo a = parametar("a", Type.INT);
        VarInfo b = parametar("b", Type.INT);
        MethodDecl prosek = metoda(k, "prosek", Type.DOUBLE, List.of(a, b));
        prosek.body.stmts.add(vrati(bin("/", uDouble(bin("+", ime(a), ime(b), Type.INT)), realan(2.0), Type.DOUBLE)));
        MethodDecl main = mainMetoda(k, println(poziv(prosek, ceo(1), ceo(2))));
        assertEquals("1.5\n", izvrsiProgram(klasa(k, main, prosek)));
    }

    @Test
    void pozivMetodeDrugeKlase() throws Exception {
        // class Pomocna { static int dupliraj(int x) { return 2 * x; } }   main: println(Pomocna.dupliraj(21));
        ClassInfo glavna = klasaInfo("Glavna");
        ClassInfo pomocna = klasaInfo("Pomocna");
        VarInfo x = parametar("x", Type.INT);
        MethodDecl dupliraj = metoda(pomocna, "dupliraj", Type.INT, List.of(x));
        dupliraj.body.stmts.add(vrati(bin("*", ceo(2), ime(x), Type.INT)));
        Name meta = new Name(1, 1, "Pomocna");
        meta.kind = Name.Kind.CLASS;
        meta.cls = pomocna;
        MethodCall c = poziv(dupliraj, ceo(21));
        MethodCall preko = new MethodCall(1, 1, meta, false, "dupliraj", c.args);
        preko.kind = MethodCall.Kind.DIRECT;
        preko.method = dupliraj.info;
        preko.type = Type.INT;
        MethodDecl main = mainMetoda(glavna, println(preko));
        assertEquals("42\n", izvrsiProgram(klasa(glavna, main), klasa(pomocna, dupliraj)));
    }

    // ---------- redosled izracunavanja sleva nadesno ----------

    @Test
    void redosledOperanada() throws Exception {
        // static int f() { print("f"); return 1; }  static int g() { print("g"); return 2; }
        // main: println(f() + g());   Java: prvo f, pa g, pa ispis zbira
        ClassInfo k = klasaInfo("Redosled");
        MethodDecl f = metoda(k, "f", Type.INT, List.of());
        f.body.stmts.add(print(tekst("f")));
        f.body.stmts.add(vrati(ceo(1)));
        MethodDecl g = metoda(k, "g", Type.INT, List.of());
        g.body.stmts.add(print(tekst("g")));
        g.body.stmts.add(vrati(ceo(2)));
        MethodDecl main = mainMetoda(k, println(bin("+", poziv(f), poziv(g), Type.INT)));
        assertEquals("fg3\n", izvrsiProgram(klasa(k, main, f, g)));
    }

    @Test
    void redosledUSpajanju() throws Exception {
        // main: println("x = " + f());   Java prvo izracuna ceo string, pa f ispisuje pre "x = "
        ClassInfo k = klasaInfo("Redosled");
        MethodDecl f = metoda(k, "f", Type.INT, List.of());
        f.body.stmts.add(print(tekst("f")));
        f.body.stmts.add(vrati(ceo(1)));
        MethodDecl main = mainMetoda(k, println(spoj(tekst("x = "), poziv(f))));
        assertEquals("fx = 1\n", izvrsiProgram(klasa(k, main, f)));
    }

    // ---------- grupa 4: objekti bez nasledjivanja ----------

    // class Brojac { int vrednost; Brojac(int pocetna) { vrednost = pocetna; }
    //                void uvecaj() { vrednost++; } int dohvati() { return vrednost; }
    //                int pomeri() { vrednost += 1000; return 1; } }
    private static final class Brojac {
        final ClassInfo info = klasaInfo("Brojac");
        final FieldDecl vrednost = polje(info, "vrednost", Type.INT, null);
        final VarInfo pocetna = parametar("pocetna", Type.INT);
        final ConstructorDecl ctor = konstruktor(info, List.of(pocetna));
        final MethodDecl uvecaj = instMetoda(info, "uvecaj", Type.VOID, List.of(), false);
        final MethodDecl dohvati = instMetoda(info, "dohvati", Type.INT, List.of(), false);
        final MethodDecl pomeri = instMetoda(info, "pomeri", Type.INT, List.of(), false);

        Brojac() {
            ctor.body.stmts.add(dodela(poljeIme(vrednost), "=", ime(pocetna)));
            uvecaj.body.stmts.add(incDec(poljeIme(vrednost), "++"));
            dohvati.body.stmts.add(vrati(poljeIme(vrednost)));
            pomeri.body.stmts.add(dodela(poljeIme(vrednost), "+=", ceo(1000)));
            pomeri.body.stmts.add(vrati(ceo(1)));
        }

        ClassDecl decl() {
            return klasa(info, List.of(vrednost), List.of(ctor), uvecaj, dohvati, pomeri);
        }

        NewExpr novi(int v) {
            return novo(info, ctor, ceo(v));
        }
    }

    @Test
    void objekatPoljaIMetode() throws Exception {
        // Brojac b = new Brojac(10); b.uvecaj(); println(b.dohvati()); println(b.vrednost);
        // Brojac isti = b; isti.uvecaj(); println(b.dohvati()); println(isti == b);
        Brojac br = new Brojac();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo b = lokalna("b", br.info.type);
        VarInfo isti = lokalna("isti", br.info.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(b, br.novi(10)),
                new ExprStmt(1, 1, pozivNa(ime(b), br.uvecaj)),
                println(pozivNa(ime(b), br.dohvati)),
                println(pristup(ime(b), br.vrednost)),
                dekl(isti, ime(b)),
                new ExprStmt(1, 1, pozivNa(ime(isti), br.uvecaj)),
                println(pozivNa(ime(b), br.dohvati)),
                println(bin("==", ime(isti), ime(b), Type.BOOLEAN)));
        assertEquals("11\n11\n12\ntrue\n", izvrsiProgram(klasa(glavna, main), br.decl()));
    }

    @Test
    void podrazumevaneVrednostiPolja() throws Exception {
        // class Tacka { double x; boolean p; Tacka s; }   (semantika dodaje prazan konstruktor)
        // Tacka t = new Tacka(); println(t.x); println(t.p); println(t.s == null); t.x = 7; println(t.x);
        ClassInfo tacka = klasaInfo("Tacka");
        FieldDecl x = polje(tacka, "x", Type.DOUBLE, null);
        FieldDecl pp = polje(tacka, "p", Type.BOOLEAN, null);
        FieldDecl sl = polje(tacka, "s", tacka.type, null);
        ConstructorDecl ctor = konstruktor(tacka, List.of());
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo t = lokalna("t", tacka.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(t, novo(tacka, ctor)),
                println(pristup(ime(t), x)),
                println(pristup(ime(t), pp)),
                println(bin("==", pristup(ime(t), sl), nul(), Type.BOOLEAN)),
                dodela(pristup(ime(t), x), "=", uDouble(ceo(7))),
                println(pristup(ime(t), x)));
        assertEquals("0.0\nfalse\ntrue\n7.0\n",
                izvrsiProgram(klasa(glavna, main), klasa(tacka, List.of(x, pp, sl), List.of(ctor))));
    }

    @Test
    void inicijalizatoriPoljaPreTelaKonstruktora() throws Exception {
        // class Racun { int stanje = 50; double kamata = 0.5; double dupla = kamata * 2;
        //               Racun(int pocetno) { println("pre: " + stanje); stanje += pocetno; } }
        // Racun r = new Racun(25); println(r.stanje); println(r.dupla);
        ClassInfo racun = klasaInfo("Racun");
        FieldDecl stanje = polje(racun, "stanje", Type.INT, ceo(50));
        FieldDecl kamata = polje(racun, "kamata", Type.DOUBLE, realan(0.5));
        FieldDecl dupla = polje(racun, "dupla", Type.DOUBLE,
                bin("*", poljeIme(kamata), uDouble(ceo(2)), Type.DOUBLE));
        VarInfo pocetno = parametar("pocetno", Type.INT);
        ConstructorDecl ctor = konstruktor(racun, List.of(pocetno));
        ctor.body.stmts.add(println(spoj(tekst("pre: "), poljeIme(stanje))));
        ctor.body.stmts.add(dodela(poljeIme(stanje), "+=", ime(pocetno)));
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo r = lokalna("r", racun.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(r, novo(racun, ctor, ceo(25))),
                println(pristup(ime(r), stanje)),
                println(pristup(ime(r), dupla)));
        assertEquals("pre: 50\n75\n1.0\n", izvrsiProgram(klasa(glavna, main),
                klasa(racun, List.of(stanje, kamata, dupla), List.of(ctor))));
    }

    @Test
    void privatnaMetodaIzKonstruktora() throws Exception {
        // class Kutija { int v; Kutija(int p) { postavi(p); } private void postavi(int x) { v = x; } }
        // println(new Kutija(5).v);
        ClassInfo kutija = klasaInfo("Kutija");
        FieldDecl v = polje(kutija, "v", Type.INT, null);
        VarInfo p = parametar("p", Type.INT);
        VarInfo x = parametar("x", Type.INT);
        ConstructorDecl ctor = konstruktor(kutija, List.of(p));
        MethodDecl postavi = instMetoda(kutija, "postavi", Type.VOID, List.of(x), true);
        postavi.body.stmts.add(dodela(poljeIme(v), "=", ime(x)));
        ctor.body.stmts.add(new ExprStmt(1, 1, pozivNaThis(postavi, ime(p))));
        ClassInfo glavna = klasaInfo("Glavna");
        MethodDecl main = mainMetoda(glavna, println(pristup(novo(kutija, ctor, ceo(5)), v)));
        assertEquals("5\n", izvrsiProgram(klasa(glavna, main),
                klasa(kutija, List.of(v), List.of(ctor), postavi)));
    }

    @Test
    void staraVrednostPoljaPrePoziva() throws Exception {
        // b.vrednost = 10; b.vrednost += b.pomeri(); println(b.vrednost);   Java: 10 + 1 = 11
        Brojac br = new Brojac();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo b = lokalna("b", br.info.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(b, br.novi(0)),
                dodela(pristup(ime(b), br.vrednost), "=", ceo(10)),
                dodela(pristup(ime(b), br.vrednost), "+=", pozivNa(ime(b), br.pomeri)),
                println(pristup(ime(b), br.vrednost)));
        assertEquals("11\n", izvrsiProgram(klasa(glavna, main), br.decl()));
    }

    @Test
    void dodelaPoljuUZaglavljuFor() throws Exception {
        // Brojac b = new Brojac(10);
        // for (int i = 0; i < 2; b.vrednost += b.pomeri()) i++;   println(b.vrednost);   Java: 12
        Brojac br = new Brojac();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo b = lokalna("b", br.info.type);
        VarInfo i = lokalna("i", Type.INT);
        MethodDecl main = mainMetoda(glavna,
                dekl(b, br.novi(10)),
                new ForStmt(1, 1, dekl(i, ceo(0)), bin("<", ime(i), ceo(2), Type.BOOLEAN),
                        dodela(pristup(ime(b), br.vrednost), "+=", pozivNa(ime(b), br.pomeri)),
                        incDec(ime(i), "++")),
                println(pristup(ime(b), br.vrednost)));
        assertEquals("12\n", izvrsiProgram(klasa(glavna, main), br.decl()));
    }

    @Test
    void redosledPoziva() throws Exception {
        // static Brojac napravi(int v) { print("[" + v + "]"); return new Brojac(v); }
        // println(napravi(1).dohvati() + napravi(2).dohvati());   Java: [1][2]3
        Brojac br = new Brojac();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo v = parametar("v", Type.INT);
        MethodDecl napravi = metoda(glavna, "napravi", br.info.type, List.of(v));
        napravi.body.stmts.add(print(spoj(spoj(tekst("["), ime(v)), tekst("]"))));
        napravi.body.stmts.add(vrati(novo(br.info, br.ctor, ime(v))));
        MethodDecl main = mainMetoda(glavna, println(bin("+",
                pozivNa(poziv(napravi, ceo(1)), br.dohvati),
                pozivNa(poziv(napravi, ceo(2)), br.dohvati), Type.INT)));
        assertEquals("[1][2]3\n", izvrsiProgram(klasa(glavna, main, napravi), br.decl()));
    }

    @Test
    void rekurzijaKrozPolje() throws Exception {
        // class Cvor { int v; Cvor sledeci; Cvor(int v, Cvor s) { this.v = v; sledeci = s; }
        //              int duzina() { if (sledeci == null) return 1; return 1 + sledeci.duzina(); } }
        // println(new Cvor(1, new Cvor(2, new Cvor(3, null))).duzina());
        ClassInfo cvor = klasaInfo("Cvor");
        FieldDecl v = polje(cvor, "v", Type.INT, null);
        FieldDecl sledeci = polje(cvor, "sledeci", cvor.type, null);
        VarInfo pv = parametar("v", Type.INT);
        VarInfo ps = parametar("s", cvor.type);
        ConstructorDecl ctor = konstruktor(cvor, List.of(pv, ps));
        ctor.body.stmts.add(dodela(pristup(ovaj(cvor), v), "=", ime(pv)));
        ctor.body.stmts.add(dodela(poljeIme(sledeci), "=", ime(ps)));
        MethodDecl duzina = instMetoda(cvor, "duzina", Type.INT, List.of(), false);
        duzina.body.stmts.add(new IfStmt(1, 1, bin("==", poljeIme(sledeci), nul(), Type.BOOLEAN),
                vrati(ceo(1)), null));
        duzina.body.stmts.add(vrati(bin("+", ceo(1), pozivNa(poljeIme(sledeci), duzina), Type.INT)));
        ClassInfo glavna = klasaInfo("Glavna");
        NewExpr lista = novo(cvor, ctor, ceo(1), novo(cvor, ctor, ceo(2), novo(cvor, ctor, ceo(3), uKlasu(nul(), cvor))));
        MethodDecl main = mainMetoda(glavna, println(pozivNa(lista, duzina)));
        assertEquals("3\n", izvrsiProgram(klasa(glavna, main),
                klasa(cvor, List.of(v, sledeci), List.of(ctor), duzina)));
    }

    // ---------- grupa 5: nasledjivanje i vtable ----------

    // class Oblik { int id; Oblik(int id) { this.id = id; print("Oblik "); println(povrsina()); }
    //               double povrsina() { return 1; } }
    // class Krug extends Oblik { double r; Krug(int id, double r) { super(id); this.r = r; }
    //               double povrsina() { return 3 * r * r + super.povrsina(); } }
    private static final class Oblici {
        final ClassInfo oblik = klasaInfo("Oblik");
        final FieldDecl id = polje(oblik, "id", Type.INT, null);
        final VarInfo pid = parametar("id", Type.INT);
        final ConstructorDecl oblikCtor = konstruktor(oblik, List.of(pid));
        final MethodDecl oblikPovrsina = instMetoda(oblik, "povrsina", Type.DOUBLE, List.of(), false);

        final ClassInfo krug = podklasaInfo("Krug", oblik);
        final FieldDecl r = polje(krug, "r", Type.DOUBLE, null);
        final VarInfo kid = parametar("id", Type.INT);
        final VarInfo kr = parametar("r", Type.DOUBLE);
        final ConstructorDecl krugCtor = konstruktor(krug, List.of(kid, kr));
        final MethodDecl krugPovrsina = instMetoda(krug, "povrsina", Type.DOUBLE, List.of(), false);

        Oblici() {
            oblikCtor.body.stmts.add(dodela(pristup(ovaj(oblik), id), "=", ime(pid)));
            oblikCtor.body.stmts.add(print(tekst("Oblik ")));
            oblikCtor.body.stmts.add(println(pozivNaThis(oblikPovrsina)));
            oblikPovrsina.body.stmts.add(vrati(uDouble(ceo(1))));

            krugCtor.superCall = superPoziv(oblikCtor, ime(kid));
            krugCtor.body.stmts.add(dodela(pristup(ovaj(krug), r), "=", ime(kr)));
            redefinise(krugPovrsina, oblikPovrsina);
            krugPovrsina.body.stmts.add(vrati(bin("+",
                    bin("*", bin("*", uDouble(ceo(3)), poljeIme(r), Type.DOUBLE), poljeIme(r), Type.DOUBLE),
                    superMetoda(oblikPovrsina), Type.DOUBLE)));
        }

        ClassDecl[] decl() {
            return new ClassDecl[]{
                    klasa(oblik, List.of(id), List.of(oblikCtor), oblikPovrsina),
                    klasa(krug, List.of(r), List.of(krugCtor), krugPovrsina)};
        }
    }

    @Test
    void virtuelniPozivIPoljeRoditelja() throws Exception {
        // Oblik o = new Krug(7, 2); println(o.povrsina()); println(o.id);
        // Oblik(...) zove povrsina() deteta pre nego sto je r postavljen: 3*0*0 + 1 = 1.0
        Oblici ob = new Oblici();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo o = lokalna("o", ob.oblik.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(o, uKlasu(novo(ob.krug, ob.krugCtor, ceo(7), uDouble(ceo(2))), ob.oblik)),
                println(pozivNa(ime(o), ob.oblikPovrsina)),
                println(pristup(ime(o), ob.id)));
        assertEquals("Oblik 1.0\n13.0\n7\n", izvrsiSaKlasama(klasa(glavna, main), ob.decl()));
    }

    @Test
    void poljeRoditeljaPrekoDeteta() throws Exception {
        // Krug k = new Krug(3, 1); println(k.id); println(k.povrsina());   (k.id je polje klase Oblik)
        Oblici ob = new Oblici();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo k = lokalna("k", ob.krug.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(k, novo(ob.krug, ob.krugCtor, ceo(3), uDouble(ceo(1)))),
                println(pristup(ime(k), ob.id)),
                println(pozivNa(ime(k), ob.krugPovrsina)));
        assertEquals("Oblik 1.0\n3\n4.0\n", izvrsiSaKlasama(klasa(glavna, main), ob.decl()));
    }

    @Test
    void roditeljBezRedefinisanja() throws Exception {
        // Oblik o = new Oblik(5); println(o.povrsina());   vtable roditelja, njegova metoda
        Oblici ob = new Oblici();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo o = lokalna("o", ob.oblik.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(o, novo(ob.oblik, ob.oblikCtor, ceo(5))),
                println(pozivNa(ime(o), ob.oblikPovrsina)));
        assertEquals("Oblik 1.0\n1.0\n", izvrsiSaKlasama(klasa(glavna, main), ob.decl()));
    }

    @Test
    void redefinisanaMetodaPrekoReferenceRoditelja() throws Exception {
        // class P { double a; P(double a) { this.a = a; } double obim() { return 4 * a; } }
        // class K extends P { K(double a) { super(a); } double obim() { return 100 + a; } }
        // P p = new K(2); println(p.obim());   P q = new P(2); println(q.obim());
        // P nema roditelja, pa je obim prvi slot u P-ovom vtable-u
        ClassInfo pi = klasaInfo("P");
        FieldDecl a = polje(pi, "a", Type.DOUBLE, null);
        VarInfo pa = parametar("a", Type.DOUBLE);
        ConstructorDecl pCtor = konstruktor(pi, List.of(pa));
        pCtor.body.stmts.add(dodela(pristup(ovaj(pi), a), "=", ime(pa)));
        MethodDecl pObim = instMetoda(pi, "obim", Type.DOUBLE, List.of(), false);
        pObim.body.stmts.add(vrati(bin("*", uDouble(ceo(4)), poljeIme(a), Type.DOUBLE)));

        ClassInfo ki = podklasaInfo("K", pi);
        VarInfo ka = parametar("a", Type.DOUBLE);
        ConstructorDecl kCtor = konstruktor(ki, List.of(ka));
        kCtor.superCall = superPoziv(pCtor, ime(ka));
        MethodDecl kObim = instMetoda(ki, "obim", Type.DOUBLE, List.of(), false);
        redefinise(kObim, pObim);
        kObim.body.stmts.add(vrati(bin("+", uDouble(ceo(100)), poljeIme(a), Type.DOUBLE)));

        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo p = lokalna("p", pi.type);
        VarInfo q = lokalna("q", pi.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(p, uKlasu(novo(ki, kCtor, uDouble(ceo(2))), pi)),
                println(pozivNa(ime(p), pObim)),
                dekl(q, novo(pi, pCtor, uDouble(ceo(2)))),
                println(pozivNa(ime(q), pObim)));
        assertEquals("102.0\n8.0\n", izvrsiSaKlasama(klasa(glavna, main),
                klasa(pi, List.of(a), List.of(pCtor), pObim),
                klasa(ki, List.of(), List.of(kCtor), kObim)));
    }

    @Test
    void podrazumevaniKonstruktoriKrozTriNivoa() throws Exception {
        // class A { int a = 1; }  class B extends A { int b = a + 1; }  class C extends B { int c = b * 10; }
        // C c = new C(); println(c.a + " " + c.b + " " + c.c);   Java: 1 2 20
        ClassInfo ai = klasaInfo("A");
        FieldDecl a = polje(ai, "a", Type.INT, ceo(1));
        ConstructorDecl aCtor = podrazumevani(ai, null);
        ClassInfo bi = podklasaInfo("B", ai);
        FieldDecl b = polje(bi, "b", Type.INT, bin("+", poljeIme(a), ceo(1), Type.INT));
        ConstructorDecl bCtor = podrazumevani(bi, aCtor);
        ClassInfo ci = podklasaInfo("C", bi);
        FieldDecl c = polje(ci, "c", Type.INT, bin("*", poljeIme(b), ceo(10), Type.INT));
        ConstructorDecl cCtor = podrazumevani(ci, bCtor);

        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo x = lokalna("x", ci.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(x, novo(ci, cCtor)),
                println(spoj(spoj(spoj(spoj(pristup(ime(x), a), tekst(" ")), pristup(ime(x), b)), tekst(" ")),
                        pristup(ime(x), c))));
        assertEquals("1 2 20\n", izvrsiSaKlasama(klasa(glavna, main),
                klasa(ai, List.of(a), List.of(aCtor)),
                klasa(bi, List.of(b), List.of(bCtor)),
                klasa(ci, List.of(c), List.of(cCtor))));
    }

    @Test
    void privatnaMetodaNijeRedefinisanje() throws Exception {
        // class A { private int tajna() { return 1; } int otkrij() { return tajna(); } }
        // class B extends A { private int tajna() { return 2; } }
        // B b = new B(); println(b.otkrij());   Java: 1
        ClassInfo ai = klasaInfo("A");
        ConstructorDecl aCtor = podrazumevani(ai, null);
        MethodDecl aTajna = instMetoda(ai, "tajna", Type.INT, List.of(), true);
        aTajna.body.stmts.add(vrati(ceo(1)));
        MethodDecl otkrij = instMetoda(ai, "otkrij", Type.INT, List.of(), false);
        otkrij.body.stmts.add(vrati(pozivNaThis(aTajna)));
        ClassInfo bi = podklasaInfo("B", ai);
        ConstructorDecl bCtor = podrazumevani(bi, aCtor);
        MethodDecl bTajna = instMetoda(bi, "tajna", Type.INT, List.of(), true);
        bTajna.body.stmts.add(vrati(ceo(2)));

        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo b = lokalna("b", bi.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(b, novo(bi, bCtor)),
                println(pozivNa(ime(b), otkrij)));
        assertEquals("1\n", izvrsiSaKlasama(klasa(glavna, main),
                klasa(ai, List.of(), List.of(aCtor), aTajna, otkrij),
                klasa(bi, List.of(), List.of(bCtor), bTajna)));
    }

    @Test
    void upcastUArgumentuIPoredjenju() throws Exception {
        // static double dupla(Oblik x) { return 2 * x.povrsina(); }
        // Krug k = new Krug(1, 1); println(dupla(k)); Oblik o = k; println(o == k);
        Oblici ob = new Oblici();
        ClassInfo glavna = klasaInfo("Glavna");
        VarInfo x = parametar("x", ob.oblik.type);
        MethodDecl dupla = metoda(glavna, "dupla", Type.DOUBLE, List.of(x));
        dupla.body.stmts.add(vrati(bin("*", uDouble(ceo(2)), pozivNa(ime(x), ob.oblikPovrsina), Type.DOUBLE)));
        VarInfo k = lokalna("k", ob.krug.type);
        VarInfo o = lokalna("o", ob.oblik.type);
        MethodDecl main = mainMetoda(glavna,
                dekl(k, novo(ob.krug, ob.krugCtor, ceo(1), uDouble(ceo(1)))),
                println(poziv(dupla, uKlasu(ime(k), ob.oblik))),
                dekl(o, uKlasu(ime(k), ob.oblik)),
                println(bin("==", ime(o), uKlasu(ime(k), ob.oblik), Type.BOOLEAN)));
        assertEquals("Oblik 1.0\n8.0\ntrue\n", izvrsiSaKlasama(klasa(glavna, main, dupla), ob.decl()));
    }

    // ---------- pomocne metode: prave cvorove vec popunjene kao posle semantike ----------

    private static ClassInfo podklasaInfo(String ime, ClassInfo roditelj) {
        return noviInfo(ime, roditelj);
    }

    private static SuperCtorCall superPoziv(ConstructorDecl roditeljski, Expr... args) {
        SuperCtorCall s = new SuperCtorCall(1, 1, Arrays.asList(args));
        s.ctor = roditeljski.info;
        return s;
    }

    // podrazumevani konstruktor koji dodaje semantika; ako klasa ima roditelja, poziva super()
    private static ConstructorDecl podrazumevani(ClassInfo vlasnik, ConstructorDecl roditeljski) {
        ConstructorDecl c = new ConstructorDecl(1, 1, EnumSet.noneOf(Modifier.class), vlasnik.name,
                List.of(), roditeljski == null ? null : superPoziv(roditeljski), blok(), true);
        c.info = new MethodInfo(vlasnik.name, vlasnik, List.of(), Type.VOID, false, false, true, c);
        vlasnik.constructors.add(c.info);
        return c;
    }

    private static void redefinise(MethodDecl dete, MethodDecl roditelj) {
        dete.info.overrides = roditelj.info;
    }

    // super.metoda(): uvek direktan poziv metode roditelja
    private static MethodCall superMetoda(MethodDecl m, Expr... args) {
        MethodCall c = new MethodCall(1, 1, null, true, m.name, Arrays.asList(args));
        c.kind = MethodCall.Kind.DIRECT;
        c.method = m.info;
        c.type = m.info.returnType;
        return c;
    }

    private static String izvrsiSaKlasama(ClassDecl glavna, ClassDecl... ostale) throws Exception {
        List<ClassDecl> sve = new ArrayList<>();
        sve.add(glavna);
        sve.addAll(Arrays.asList(ostale));
        return pokreni(new CGenerator().generate(new Program(1, 1, "Test.java", sve)));
    }

    private static FieldDecl polje(ClassInfo vlasnik, String ime, Type tip, Expr init) {
        TypeNode t = new TypeNode(1, 1, tip.toString());
        t.resolved = tip;
        FieldDecl f = new FieldDecl(1, 1, EnumSet.noneOf(Modifier.class), t, ime, init);
        f.info = new FieldInfo(ime, tip, vlasnik, false, f);
        vlasnik.fields.put(ime, f.info);
        return f;
    }

    // samo ime polja unutar klase: vrednost (znaci this.vrednost)
    private static Name poljeIme(FieldDecl f) {
        Name e = new Name(1, 1, f.name);
        e.kind = Name.Kind.FIELD;
        e.field = f.info;
        e.type = f.info.type;
        return e;
    }

    private static FieldAccess pristup(Expr objekat, FieldDecl f) {
        FieldAccess e = new FieldAccess(1, 1, objekat, f.name);
        e.field = f.info;
        e.type = f.info.type;
        return e;
    }

    private static ThisExpr ovaj(ClassInfo k) {
        ThisExpr e = new ThisExpr(1, 1);
        e.type = k.type;
        return e;
    }

    private static NullLit nul() {
        NullLit e = new NullLit(1, 1);
        e.type = Type.NULL;
        return e;
    }

    private static <T extends Expr> T uKlasu(T e, ClassInfo k) {
        e.implicitTo = k.type;
        return e;
    }

    private static ConstructorDecl konstruktor(ClassInfo vlasnik, List<VarInfo> parametri) {
        ConstructorDecl c = new ConstructorDecl(1, 1, EnumSet.noneOf(Modifier.class), vlasnik.name,
                parametriOd(parametri), null, blok(), false);
        c.info = new MethodInfo(vlasnik.name, vlasnik, tipoviOd(parametri), Type.VOID, false, false, true, c);
        vlasnik.constructors.add(c.info);
        return c;
    }

    private static MethodDecl instMetoda(ClassInfo vlasnik, String ime, Type povratni,
                                         List<VarInfo> parametri, boolean privatna) {
        TypeNode rt = new TypeNode(1, 1, povratni.toString());
        rt.resolved = povratni;
        MethodDecl m = new MethodDecl(1, 1,
                privatna ? EnumSet.of(Modifier.PRIVATE) : EnumSet.noneOf(Modifier.class),
                rt, ime, parametriOd(parametri), blok());
        m.info = new MethodInfo(ime, vlasnik, tipoviOd(parametri), povratni, false, privatna, false, m);
        vlasnik.methods.add(m.info);
        return m;
    }

    // objekat.metoda(args): private ide direktno, ostale preko vtable-a (VIRTUAL)
    private static MethodCall pozivNa(Expr objekat, MethodDecl m, Expr... args) {
        MethodCall c = new MethodCall(1, 1, objekat, false, m.name, Arrays.asList(args));
        c.kind = m.info.isPrivate ? MethodCall.Kind.DIRECT : MethodCall.Kind.VIRTUAL;
        c.method = m.info;
        c.type = m.info.returnType;
        return c;
    }

    // metoda(args) unutar klase, bez objekta (znaci this.metoda)
    private static MethodCall pozivNaThis(MethodDecl m, Expr... args) {
        MethodCall c = new MethodCall(1, 1, null, false, m.name, Arrays.asList(args));
        c.kind = m.info.isPrivate ? MethodCall.Kind.DIRECT : MethodCall.Kind.VIRTUAL;
        c.method = m.info;
        c.type = m.info.returnType;
        return c;
    }

    private static NewExpr novo(ClassInfo k, ConstructorDecl ctor, Expr... args) {
        NewExpr e = new NewExpr(1, 1, k.name, Arrays.asList(args));
        e.cls = k;
        e.ctor = ctor.info;
        e.type = k.type;
        return e;
    }

    private static ClassDecl klasa(ClassInfo info, List<FieldDecl> polja, List<ConstructorDecl> konstruktori,
                                   MethodDecl... metode) {
        ClassDecl c = info.decl;
        c.fields.addAll(polja);
        c.constructors.addAll(konstruktori);
        c.methods.addAll(Arrays.asList(metode));
        return c;
    }

    private static List<Param> parametriOd(List<VarInfo> parametri) {
        List<Param> ps = new ArrayList<>();
        for (VarInfo v : parametri) {
            TypeNode t = new TypeNode(1, 1, v.type.toString());
            t.resolved = v.type;
            Param p = new Param(1, 1, t, v.name);
            p.info = v;
            ps.add(p);
        }
        return ps;
    }

    private static List<Type> tipoviOd(List<VarInfo> parametri) {
        List<Type> ts = new ArrayList<>();
        for (VarInfo v : parametri) ts.add(v.type);
        return ts;
    }

    private static VarInfo parametar(String ime, Type tip) {
        return new VarInfo(ime, tip, true, null);
    }

    private static Block blok(Stmt... naredbe) {
        return new Block(1, 1, new ArrayList<>(Arrays.asList(naredbe)));
    }

    private static ReturnStmt vrati(Expr vrednost) {
        return new ReturnStmt(1, 1, vrednost);
    }

    // "tekst" + izraz, kao u argumentu ispisa
    private static Binary spoj(Expr l, Expr r) {
        return bin("+", l, r, Type.STRING);
    }

    // ClassDecl se pravi odmah (prazan), jer semantika uvek upisuje ClassInfo.decl;
    // clanovi se dodaju kasnije preko klasa(...)
    private static ClassInfo klasaInfo(String ime) {
        return noviInfo(ime, null);
    }

    private static ClassInfo noviInfo(String ime, ClassInfo roditelj) {
        ClassDecl d = new ClassDecl(1, 1, ime, roditelj == null ? null : roditelj.name,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        ClassInfo c = new ClassInfo(ime, d);
        c.parent = roditelj;
        d.info = c;
        return c;
    }

    // static metoda sa praznim telom; naredbe se dodaju u body.stmts (zbog rekurzije)
    private static MethodDecl metoda(ClassInfo vlasnik, String ime, Type povratni, List<VarInfo> parametri) {
        List<Param> ps = new ArrayList<>();
        List<Type> tipovi = new ArrayList<>();
        for (VarInfo v : parametri) {
            TypeNode t = new TypeNode(1, 1, v.type.toString());
            t.resolved = v.type;
            Param p = new Param(1, 1, t, v.name);
            p.info = v;
            ps.add(p);
            tipovi.add(v.type);
        }
        TypeNode rt = new TypeNode(1, 1, povratni.toString());
        rt.resolved = povratni;
        MethodDecl m = new MethodDecl(1, 1, EnumSet.of(Modifier.STATIC), rt, ime, ps, blok());
        m.info = new MethodInfo(ime, vlasnik, tipovi, povratni, true, false, false, m);
        vlasnik.methods.add(m.info);
        return m;
    }

    private static MethodDecl mainMetoda(ClassInfo vlasnik, Stmt... naredbe) {
        TypeNode rt = new TypeNode(1, 1, "void");
        rt.resolved = Type.VOID;
        MethodDecl m = new MethodDecl(1, 1, EnumSet.of(Modifier.PUBLIC, Modifier.STATIC), rt, "main",
                List.of(new Param(1, 1, new TypeNode(1, 1, "String[]"), "args")), blok(naredbe));
        m.info = new MethodInfo("main", vlasnik, List.of(), Type.VOID, true, false, false, m);
        vlasnik.methods.add(m.info);
        return m;
    }

    // poziv staticke metode iz iste klase: ime(args)
    private static MethodCall poziv(MethodDecl m, Expr... args) {
        MethodCall c = new MethodCall(1, 1, null, false, m.name, Arrays.asList(args));
        c.kind = MethodCall.Kind.DIRECT;
        c.method = m.info;
        c.type = m.info.returnType;
        return c;
    }

    private static ClassDecl klasa(ClassInfo info, MethodDecl... metode) {
        return klasa(info, List.of(), List.of(), metode);
    }

    private static String izvrsiProgram(ClassDecl... klase) throws Exception {
        return pokreni(new CGenerator().generate(new Program(1, 1, "Test.java", Arrays.asList(klase))));
    }

    private static VarInfo lokalna(String ime, Type tip) {
        return new VarInfo(ime, tip, false, null);
    }

    private static IntLit ceo(int v) {
        IntLit e = new IntLit(1, 1, v);
        e.type = Type.INT;
        return e;
    }

    private static DoubleLit realan(double v) {
        DoubleLit e = new DoubleLit(1, 1, v);
        e.type = Type.DOUBLE;
        return e;
    }

    private static BoolLit logicki(boolean v) {
        BoolLit e = new BoolLit(1, 1, v);
        e.type = Type.BOOLEAN;
        return e;
    }

    private static StringLit tekst(String v) {
        StringLit e = new StringLit(1, 1, v);
        e.type = Type.STRING;
        return e;
    }

    private static Name ime(VarInfo v) {
        Name e = new Name(1, 1, v.name);
        e.kind = v.isParam ? Name.Kind.PARAM : Name.Kind.LOCAL;
        e.var = v;
        e.type = v.type;
        return e;
    }

    private static Binary bin(String op, Expr l, Expr r, Type tip) {
        Binary e = new Binary(1, 1, op, l, r);
        e.type = tip;
        return e;
    }

    private static Unary unarni(String op, Expr operand, Type tip) {
        Unary e = new Unary(1, 1, op, operand);
        e.type = tip;
        return e;
    }

    private static Cast kastUInt(Expr operand) {
        TypeNode t = new TypeNode(1, 1, "int");
        t.resolved = Type.INT;
        Cast e = new Cast(1, 1, t, operand);
        e.type = Type.INT;
        return e;
    }

    private static <T extends Expr> T uDouble(T e) {
        e.implicitTo = Type.DOUBLE;
        return e;
    }

    private static VarDeclStmt dekl(VarInfo v, Expr init) {
        TypeNode t = new TypeNode(1, 1, v.type.toString());
        t.resolved = v.type;
        VarDeclStmt s = new VarDeclStmt(1, 1, t, v.name, init);
        s.info = v;
        return s;
    }

    private static AssignStmt dodela(Expr cilj, String op, Expr vrednost) {
        return new AssignStmt(1, 1, cilj, op, vrednost);
    }

    private static IncDecStmt incDec(Expr cilj, String op) {
        return new IncDecStmt(1, 1, cilj, op);
    }

    private static ExprStmt println(Expr arg) {
        return ispis(MethodCall.Kind.PRINTLN, "println", arg);
    }

    private static ExprStmt print(Expr arg) {
        return ispis(MethodCall.Kind.PRINT, "print", arg);
    }

    private static ExprStmt ispis(MethodCall.Kind kind, String ime, Expr arg) {
        MethodCall c = new MethodCall(1, 1, new FieldAccess(1, 1, new Name(1, 1, "System"), "out"),
                false, ime, arg == null ? List.of() : List.of(arg));
        c.kind = kind;
        c.type = Type.VOID;
        return new ExprStmt(1, 1, c);
    }

    // Napravi class Test { static void main(String[] args) { naredbe } }, generise C i pokrene ga.
    private static String izvrsi(Stmt... naredbe) throws Exception {
        MethodDecl main = new MethodDecl(1, 1, EnumSet.of(Modifier.PUBLIC, Modifier.STATIC),
                new TypeNode(1, 1, "void"), "main",
                List.of(new Param(1, 1, new TypeNode(1, 1, "String[]"), "args")),
                blok(naredbe));
        ClassDecl klasa = new ClassDecl(1, 1, "Test", null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of(main)));
        ClassInfo info = new ClassInfo("Test", klasa);
        klasa.info = info;
        main.info = new MethodInfo("main", info, List.of(), Type.VOID, true, false, false, main);
        info.methods.add(main.info);
        return pokreni(new CGenerator().generate(new Program(1, 1, "Test.java", List.of(klasa))));
    }

    // Prevede C kod gcc-om sa runtime-om, pokrene ga i vrati ispis.
    private static String pokreni(String c) throws Exception {
        Path dir = Files.createTempDirectory("darmar-test");
        Path izvor = dir.resolve("program.c");
        Path program = dir.resolve("program");
        Files.writeString(izvor, c);

        Process gcc = new ProcessBuilder("gcc", "-std=c11", "-fwrapv", "-Iruntime",
                izvor.toString(), "runtime/darmar_rt.c", "-o", program.toString())
                .redirectErrorStream(true).start();
        String gccIzlaz = new String(gcc.getInputStream().readAllBytes());
        assertEquals(0, gcc.waitFor(), "gcc nije preveo generisani kod:\n" + gccIzlaz + "\n" + c);

        Process run = new ProcessBuilder(program.toString()).start();
        String izlaz = new String(run.getInputStream().readAllBytes());
        assertTrue(run.waitFor(10, TimeUnit.SECONDS), "program se nije zavrsio");
        return izlaz.replace("\r\n", "\n");      // na Windows-u stdout u text modu pise \r\n
    }
}