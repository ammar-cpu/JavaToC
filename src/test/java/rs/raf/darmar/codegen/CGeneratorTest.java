package rs.raf.darmar.codegen;

import org.junit.jupiter.api.Test;
import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.MethodInfo;
import rs.raf.darmar.semantic.Type;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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