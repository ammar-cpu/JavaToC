package rs.raf.darmar;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import rs.raf.darmar.ast.AstPrinter;
import rs.raf.darmar.ast.Program;
import rs.raf.darmar.codegen.CGenerator;
import rs.raf.darmar.error.CompileError;
import rs.raf.darmar.parser.AstBuilder;
import rs.raf.darmar.parser.ThrowingErrorListener;
import rs.raf.darmar.semantic.ClassCollector;
import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.HierarchyChecker;
import rs.raf.darmar.semantic.TypeChecker;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        String input = null;
        String output = null;
        boolean tokens = false, ast = false, run = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-o" -> {
                    if (i + 1 >= args.length) usage("posle -o mora ime izlaznog fajla");
                    output = args[++i];
                }
                case "--tokens" -> tokens = true;
                case "--ast" -> ast = true;
                case "--run" -> run = true;
                case "-h", "--help" -> usage(null);
                default -> {
                    if (args[i].startsWith("-")) usage("nepoznata opcija " + args[i]);
                    if (input != null) usage("prevodi se jedan fajl");
                    input = args[i];
                }
            }
        }
        if (input == null) usage("nije zadat ulazni fajl");
        if (output == null) output = input.replaceAll("\\.java$", "") + ".c";

        String source;
        try {
            source = Files.readString(Path.of(input));
        } catch (IOException e) {
            System.err.println("darmar: ne mogu da procitam " + input);
            System.exit(2);
            return;
        }

        Program program;
        try {
            if (tokens) {
                printTokens(input, source);
                return;
            }
            program = analyze(input, source);
        } catch (CompileError e) {
            System.err.println(e);
            System.exit(1);
            return;
        }

        if (ast) {
            System.out.print(program.accept(new AstPrinter()));
            return;
        }

        String c = new CGenerator().generate(program);
        try {
            Files.writeString(Path.of(output), c);
        } catch (IOException e) {
            System.err.println("darmar: ne mogu da upisem " + output);
            System.exit(2);
        }

        if (run) {
            System.exit(compileAndRun(output));
        }
    }

    // parser -> AstBuilder -> semantika u 3 prolaza; prva greska se baca kao CompileError
    private static Program analyze(String file, String source) {
        Program program = new AstBuilder(file).build(parse(file, source));
        Map<String, ClassInfo> classes = new ClassCollector(program).collect();
        new HierarchyChecker(program, classes).check();
        new TypeChecker(program, classes).check();
        return program;
    }

    // --run: gcc sa istim opcijama kao scripts/run_tests.sh, pa pokretanje.
    // Runtime se trazi u runtime/ pored darmar.jar-a (target/..), ili u tekucem direktorijumu.
    private static int compileAndRun(String cFile) {
        Path runtime = findRuntime();
        // bez .c na kraju izvrsni fajl dobija .out, da gcc ne bi prepisao izvorni kod
        String base = cFile.endsWith(".c") ? cFile.substring(0, cFile.length() - 2) : cFile + ".out";
        Path exe = Path.of(base + (isWindows() ? ".exe" : ""));
        try {
            int gcc = new ProcessBuilder("gcc", "-std=c11", "-fwrapv", "-O2",
                    "-I" + runtime, cFile, runtime.resolve("darmar_rt.c").toString(),
                    "-o", exe.toString())
                    .inheritIO().start().waitFor();
            if (gcc != 0) {
                System.err.println("darmar: gcc nije preveo " + cFile);
                return 1;
            }
            return new ProcessBuilder(List.of(exe.toAbsolutePath().toString()))
                    .inheritIO().start().waitFor();
        } catch (IOException e) {
            System.err.println("darmar: ne mogu da pokrenem gcc ili program: " + e.getMessage());
            return 2;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 2;
        }
    }

    private static Path findRuntime() {
        try {
            Path jar = Path.of(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path candidate = jar.getParent().getParent().resolve("runtime");
            if (Files.isRegularFile(candidate.resolve("darmar_rt.c"))) return candidate;
        } catch (Exception ignored) {
            // pada se na tekuci direktorijum
        }
        return Path.of("runtime");
    }

    private static boolean isWindows() {
        return File.separatorChar == '\\';
    }

    private static DarmarLexer lexer(String file, String source) {
        DarmarLexer lexer = new DarmarLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new ThrowingErrorListener(file));
        return lexer;
    }

    private static DarmarParser.ProgramContext parse(String file, String source) {
        DarmarParser parser = new DarmarParser(new CommonTokenStream(lexer(file, source)));
        parser.removeErrorListeners();
        parser.addErrorListener(new ThrowingErrorListener(file));
        return parser.program();
    }

    private static void printTokens(String file, String source) {
        DarmarLexer lexer = lexer(file, source);
        for (Token t = lexer.nextToken(); t.getType() != Token.EOF; t = lexer.nextToken()) {
            String name = DarmarLexer.VOCABULARY.getSymbolicName(t.getType());
            System.out.printf("%d:%d\t%s\t%s%n", t.getLine(), t.getCharPositionInLine() + 1, name, t.getText());
        }
    }

    private static void usage(String error) {
        if (error != null) System.err.println("darmar: " + error);
        System.err.println("""
                upotreba: darmar Ulaz.java [-o izlaz.c] [--tokens] [--ast] [--run]
                  -o izlaz.c   ime izlaznog C fajla (podrazumevano Ulaz.c)
                  --tokens     ispisi tokene i stani
                  --ast        ispisi AST i stani
                  --run        prevedi, pozovi gcc i pokreni program""");
        System.exit(error == null ? 0 : 2);
    }
}