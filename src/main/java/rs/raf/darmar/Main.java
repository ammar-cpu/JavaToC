package rs.raf.darmar;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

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

        if (tokens) {
            printTokens(source);
            return;
        }

        // TODO: parser -> AstBuilder -> semantika (3 prolaza) -> CGenerator
        // TODO: --ast ispisuje AST, --run poziva gcc i pokrece program
        System.err.println("darmar: prevodjenje jos nije implementirano");
        System.exit(1);
    }

    private static void printTokens(String source) {
        DarmarLexer lexer = new DarmarLexer(CharStreams.fromString(source));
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
