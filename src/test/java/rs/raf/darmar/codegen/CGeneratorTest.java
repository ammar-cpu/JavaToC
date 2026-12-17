package rs.raf.darmar.codegen;

import org.junit.jupiter.api.Test;
import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.ClassInfo;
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

    // ---------- pomocne metode: prave cvorove vec popunjene kao posle semantike ----------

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

    private static ClassInfo klasaInfo(String ime) {
        return new ClassInfo(ime, null);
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
        ClassDecl c = new ClassDecl(1, 1, info.name, null,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(Arrays.asList(metode)));
        c.info = info;
        return c;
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
        return izlaz;
    }
}