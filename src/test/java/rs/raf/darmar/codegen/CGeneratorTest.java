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

    // ---------- pomocne metode: prave cvorove vec popunjene kao posle semantike ----------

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
        e.kind = Name.Kind.LOCAL;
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
                new Block(1, 1, Arrays.asList(naredbe)));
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