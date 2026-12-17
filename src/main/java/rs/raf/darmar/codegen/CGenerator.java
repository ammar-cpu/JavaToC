package rs.raf.darmar.codegen;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class CGenerator implements AstVisitor<String> {

    // Rezervisane reci i imena iz C-a / runtime-a / zaglavlja koja ne smeju da se pojave
    // kao imena promenljivih u generisanom kodu
    private static final Set<String> C_RESERVED = Set.of(
            "auto", "break", "case", "char", "const", "continue", "default",
            "do", "double", "else", "enum", "extern", "float", "for", "goto",
            "if", "inline", "int", "long", "register", "restrict", "return",
            "short", "signed", "sizeof", "static", "struct", "switch",
            "typedef", "union", "unsigned", "void", "volatile", "while",
            "_Bool", "_Complex", "_Imaginary", "_Alignas", "_Alignof", "_Atomic",
            "_Generic", "_Noreturn", "_Static_assert", "_Thread_local",
            "main", "int32_t", "size_t", "NULL",
            // makroi iz stdint.h / stdlib.h koje generisani kod ukljucuje
            "INT32_MIN", "INT32_MAX", "SIZE_MAX", "EXIT_SUCCESS", "EXIT_FAILURE",
            "RAND_MAX", "MB_CUR_MAX"
    );

    private static final String INDENT = "    ";

    // Privremene promenljive tekuce funkcije (za redosled izracunavanja, vidi ordered)
    private List<String> temps;
    private int tempCounter;

    public String generate(Program program) {
        return program.accept(this);
    }

    // KONVERZIJA TIPOVA
    private String cType(Type t) {
        return switch (t.kind) {
            case INT -> "int32_t";
            case DOUBLE -> "double";
            case BOOLEAN -> "int";
            case STRING -> "const char*";
            case VOID -> "void";
            default -> throw new UnsupportedOperationException(
                    "Nepodrzan tip: " + t.kind
            );
        };
    }

    // FUNKCIJA ZA ISPIS
    private String printFunction(Type t) {
        return switch (t.kind) {
            case INT -> "darmar_print_int";
            case DOUBLE -> "darmar_print_double";
            case BOOLEAN -> "darmar_print_bool";
            case STRING -> "darmar_print_str";
            default -> throw new UnsupportedOperationException(
                    "Nepodrzan tip za ispis: " + t.kind
            );
        };
    }

    // IME PROMENLJIVE U C-u
    // Ako se ime poklapa sa C kljucnom recju ili runtime prefiksom,
    // dodaje se '_' da generisani kod ne bi pukao pri kompajliranju.
    private String cName(String name) {
        if (C_RESERVED.contains(name) || name.startsWith("darmar_")) {
            return name + "_";
        }
        return name;
    }

    // IME METODE U C-u: Klasa__metoda
    // Sva imena funkcija idu kroz ovu metodu, pa je overloading (dodavanje tipova
    // parametara u ime) kasnije izmena na jednom mestu.
    private String methodName(MethodInfo m) {
        return m.owner.name + "__" + m.name;
    }

    // IMPLICITNA KONVERZIJA
    // Semantika upisuje implicitTo kad se izraz pretvara u drugi tip
    // (int -> double, kasnije i potklasa -> nadklasa), generator samo dodaje kast.
    // Svaki izraz se generise preko ove metode, a ne direktno sa accept.
    // Konverzija u String (operand spajanja) se ne kastuje, ispis je radi sam.
    private String expr(Expr e) {
        String code = e.accept(this);
        if (e.implicitTo == null || e.implicitTo.kind == Type.Kind.STRING) {
            return code;
        }
        return "(" + cType(e.implicitTo) + ")(" + code + ")";
    }

    // Tip vrednosti posle implicitne konverzije
    private Type effectiveType(Expr e) {
        if (e.implicitTo == null || e.implicitTo.kind == Type.Kind.STRING) {
            return e.type;
        }
        return e.implicitTo;
    }

    // ---------------------------------------------------------------------
    // REDOSLED IZRACUNAVANJA
    // U C-u redosled operanada (a + b, argumenti f(a, b)) nije definisan, a u Javi je
    // sleva nadesno. Kad bi to moglo da promeni rezultat, raniji operand se izracuna u
    // privremenu promenljivu pomocu zarez-operatora, koji jeste tacka sekvenciranja:
    //     f() + g()   ->   (darmar_t1 = f(), darmar_t1 + g())
    // Privremene promenljive se deklarisu na pocetku funkcije.
    // ---------------------------------------------------------------------

    // Da li izraz moze da ima bocni efekat (poziv ili new)
    private boolean hasSideEffects(Expr e) {
        if (e instanceof MethodCall || e instanceof NewExpr) return true;
        if (e instanceof Binary b) return hasSideEffects(b.left) || hasSideEffects(b.right);
        if (e instanceof Unary u) return hasSideEffects(u.operand);
        if (e instanceof Cast c) return hasSideEffects(c.operand);
        if (e instanceof FieldAccess f) return hasSideEffects(f.target);
        return false;
    }

    // Da li vrednost izraza sigurno ne moze da promeni neki poziv izmedju.
    // Lokalne promenljive i parametri su sigurni jer Java nema reference na njih;
    // polja nisu, jer ih pozvana metoda moze promeniti.
    private boolean isStable(Expr e) {
        if (e instanceof IntLit || e instanceof DoubleLit || e instanceof BoolLit
                || e instanceof StringLit || e instanceof NullLit || e instanceof ThisExpr) {
            return true;
        }
        if (e instanceof Name n) return n.kind != Name.Kind.FIELD;
        if (e instanceof Unary u) return isStable(u.operand);
        if (e instanceof Cast c) return isStable(c.operand);
        if (e instanceof Binary b) return isStable(b.left) && isStable(b.right);
        return false;
    }

    private String newTemp(Type t) {
        if (temps == null) {
            throw new IllegalStateException("Privremena promenljiva van funkcije");
        }
        String name = "darmar_t" + (++tempCounter);
        temps.add(cType(t) + " " + name + ";");
        return name;
    }

    // Generise operande koji se u Javi izracunavaju redom. Operand ide u privremenu
    // promenljivu ako nije stabilan, a neki kasniji operand ima bocni efekat.
    // Dodele privremenim promenljivama se upisuju u prefix.
    private List<String> ordered(List<Expr> es, List<String> prefix) {
        return ordered(es, prefix, false);
    }

    // asArgs: operandi su argumenti poziva, pa im ne trebaju sopstvene spoljne zagrade
    private List<String> ordered(List<Expr> es, List<String> prefix, boolean asArgs) {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < es.size(); i++) {
            Expr e = es.get(i);
            boolean laterEffect = false;
            for (int j = i + 1; j < es.size(); j++) {
                laterEffect |= hasSideEffects(es.get(j));
            }
            if (laterEffect && !isStable(e)) {
                String t = newTemp(effectiveType(e));
                prefix.add(t + " = " + expr(e));
                codes.add(t);
            } else {
                codes.add(asArgs ? unwrap(e) : expr(e));
            }
        }
        return codes;
    }

    // (p1, p2, code) ili samo code ako nema prefiksa
    private static String withPrefix(List<String> prefix, String code) {
        if (prefix.isEmpty()) return code;
        return "(" + String.join(", ", prefix) + ", " + code + ")";
    }

    // Telo funkcije sa sopstvenim privremenim promenljivama, deklarisanim na pocetku.
    // Koristice ga i konstruktori.
    private String functionBody(Supplier<String> body) {
        List<String> savedTemps = temps;
        int savedCounter = tempCounter;
        temps = new ArrayList<>();
        tempCounter = 0;
        try {
            String code = body.get();                    // "{\n...}\n"
            if (temps.isEmpty()) return code;
            StringBuilder decls = new StringBuilder();
            for (String t : temps) decls.append(INDENT).append(t).append("\n");
            return "{\n" + decls + code.substring(2);
        } finally {
            temps = savedTemps;
            tempCounter = savedCounter;
        }
    }

    // ---------------------------------------------------------------------
    // POMOCNE ZA NAREDBE
    // ---------------------------------------------------------------------

    private static String indent(String code) {
        StringBuilder sb = new StringBuilder();
        for (String line : code.split("\n", -1)) {
            if (!line.isEmpty()) sb.append(INDENT).append(line);
            sb.append("\n");
        }
        sb.setLength(sb.length() - 1);                   // split dodaje jedan "\n" viska
        return sb.toString();
    }

    // Telo if/while/for uvek u viticastim zagradama (nema dvosmislenog else-a)
    private String body(Stmt s) {
        if (s instanceof Block) return s.accept(this);
        return "{\n" + indent(s.accept(this)) + "}\n";
    }

    // Naredba bez ";\n" na kraju, za zaglavlje for petlje
    private String bare(Stmt s) {
        if (s == null) return "";
        String code = s.accept(this);
        if (!code.endsWith(";\n")) {
            throw new IllegalStateException("Ocekivana prosta naredba u for: " + code);
        }
        return code.substring(0, code.length() - 2);
    }

    // Binary i Unary su uvek u zagradama; gde vec stoje unutar zagrada
    // (uslov, argument poziva) skida se jedan par, da ne bude if ((n > 10))
    private String unwrap(Expr e) {
        String code = expr(e);
        if ((e instanceof Binary || e instanceof Unary) && e.implicitTo == null
                && code.startsWith("(") && code.endsWith(")")) {
            String inner = code.substring(1, code.length() - 1);
            // (darmar_t1 = f(), ...) mora da zadrzi zagrade, inace bi zarez u
            // argumentu poziva postao separator argumenata
            if (!hasTopLevelComma(inner)) return inner;
        }
        return code;
    }

    private static boolean hasTopLevelComma(String code) {
        int depth = 0;
        boolean inString = false;
        for (int i = 0; i < code.length(); i++) {
            char ch = code.charAt(i);
            if (inString) {
                if (ch == '\\') i++;
                else if (ch == '"') inString = false;
            } else if (ch == '"') {
                inString = true;
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == ',' && depth == 0) {
                return true;
            }
        }
        return false;
    }

    private String cond(Expr e) {
        return unwrap(e);
    }

    // ---------------------------------------------------------------------
    // PROGRAM
    // ---------------------------------------------------------------------

    @Override
    public String visit(Program n) {
        StringBuilder sb = new StringBuilder();

        sb.append("#include \"darmar_rt.h\"\n\n");

        // Prototipovi svih metoda, pa redosled definicija nije bitan
        // (main poziva metodu ispod sebe, jedna klasa poziva drugu)
        for (ClassDecl c : n.classes) {
            for (MethodDecl m : c.methods) {
                sb.append(signature(m)).append(";\n");
            }
        }
        sb.append("\n");

        for (ClassDecl c : n.classes) {
            sb.append(c.accept(this));
        }

        sb.append("int main(void) {\n");
        sb.append(INDENT).append(methodName(findMain(n).info)).append("();\n");
        sb.append(INDENT).append("return 0;\n");
        sb.append("}\n");

        return sb.toString();
    }

    // public static void main(String[] args)
    private static boolean isMain(MethodDecl m) {
        return m.name.equals("main") && m.isStatic()
                && m.returnType.name.equals("void")
                && m.params.size() == 1
                && m.params.get(0).type.name.equals("String[]");
    }

    private MethodDecl findMain(Program n) {
        for (ClassDecl c : n.classes) {
            for (MethodDecl m : c.methods) {
                if (isMain(m)) return m;
            }
        }
        throw new IllegalStateException("Program nema metodu main");
    }

    // CLASS
    @Override
    public String visit(ClassDecl n) {
        StringBuilder sb = new StringBuilder();

        for (MethodDecl m : n.methods) {
            sb.append(m.accept(this));
            sb.append("\n");
        }

        return sb.toString();
    }

    // METHOD
    // Potpis: povratni tip, ime i parametri. main nema parametre u C-u (args se ne koristi).
    private String signature(MethodDecl m) {
        StringBuilder sb = new StringBuilder();
        sb.append(cType(m.info.returnType)).append(" ").append(methodName(m.info)).append("(");
        if (isMain(m) || m.params.isEmpty()) {
            sb.append("void");
        } else {
            for (int i = 0; i < m.params.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(m.params.get(i).accept(this));
            }
        }
        return sb.append(")").toString();
    }

    @Override
    public String visit(MethodDecl n) {
        // TODO: instance metode dobijaju prvi parametar this (objekti)
        return signature(n) + " " + functionBody(() -> n.body.accept(this));
    }

    @Override
    public String visit(Param n) {
        Type t = n.info != null ? n.info.type : n.type.resolved;
        return cType(t) + " " + cName(n.name);
    }

    @Override
    public String visit(TypeNode n) {
        return cType(n.resolved);
    }

    // ---------------------------------------------------------------------
    // NAREDBE
    // ---------------------------------------------------------------------

    @Override
    public String visit(Block n) {
        StringBuilder sb = new StringBuilder();

        sb.append("{\n");
        for (Stmt stmt : n.stmts) {
            sb.append(indent(stmt.accept(this)));
        }
        sb.append("}\n");

        return sb.toString();
    }

    @Override
    public String visit(VarDeclStmt n) {
        StringBuilder sb = new StringBuilder();

        sb.append(cType(n.info.type));
        sb.append(" ");
        sb.append(cName(n.name));

        if (n.init != null) {
            sb.append(" = ");
            sb.append(unwrap(n.init));
        }

        sb.append(";\n");

        return sb.toString();
    }

    // TODO: kad cilj bude polje (p.x = f()), objekat p mora da se izracuna pre f()
    @Override
    public String visit(AssignStmt n) {
        return n.target.accept(this)
                + " " + n.op + " "
                + unwrap(n.value)
                + ";\n";
    }

    @Override
    public String visit(IncDecStmt n) {
        return n.target.accept(this)
                + n.op
                + ";\n";
    }

    // Izrazi ne nose ';' - dodaje ga iskaz
    @Override
    public String visit(ExprStmt n) {
        return n.expr.accept(this) + ";\n";
    }

    @Override
    public String visit(IfStmt n) {
        String code = "if (" + cond(n.cond) + ") " + body(n.thenStmt);
        if (n.elseStmt == null) {
            return code;
        }
        // "}\n" -> "} else ..."; else if ostaje u istom redu
        String elseCode = n.elseStmt instanceof IfStmt
                ? n.elseStmt.accept(this)
                : body(n.elseStmt);
        return code.substring(0, code.length() - 1) + " else " + elseCode;
    }

    @Override
    public String visit(WhileStmt n) {
        return "while (" + cond(n.cond) + ") " + body(n.body);
    }

    // Init i update su naredbe (deklaracija, dodela, ++, poziv), pa im se skida ";\n".
    // Bez uslova je beskonacna petlja, kao u Javi.
    @Override
    public String visit(ForStmt n) {
        return "for (" + bare(n.init) + "; "
                + (n.cond == null ? "" : cond(n.cond)) + "; "
                + bare(n.update) + ") "
                + body(n.body);
    }

    @Override
    public String visit(BreakStmt n) {
        return "break;\n";
    }

    @Override
    public String visit(ContinueStmt n) {
        return "continue;\n";
    }

    @Override
    public String visit(ReturnStmt n) {
        if (n.value == null) {
            return "return;\n";
        }
        return "return " + unwrap(n.value) + ";\n";
    }

    // ---------------------------------------------------------------------
    // IZRAZI
    // ---------------------------------------------------------------------

    // Integer.MIN_VALUE se ne pise kao -2147483648: to je u C-u unarni minus nad
    // 2147483648, koji ne staje u int, pa je ceo izraz tipa long i racun ide u 64 bita.
    @Override
    public String visit(IntLit n) {
        if (n.value == Integer.MIN_VALUE) {
            return "(-2147483647 - 1)";
        }
        return String.valueOf(n.value);
    }

    // Double.toString daje 2.5, 1.0E10, 4.9E-324 - sve su ispravni C literali
    @Override
    public String visit(DoubleLit n) {
        return Double.toString(n.value);
    }

    @Override
    public String visit(BoolLit n) {
        return n.value ? "1" : "0";
    }

    // '?' se escape-uje jer gcc sa -std=c11 ukljucuje trigrafe: "??!" bi postalo "|"
    @Override
    public String visit(StringLit n) {
        String s = n.value;

        s = s.replace("\\", "\\\\");
        s = s.replace("\"", "\\\"");
        s = s.replace("?", "\\?");
        s = s.replace("\n", "\\n");
        s = s.replace("\t", "\\t");
        s = s.replace("\r", "\\r");

        return "\"" + s + "\"";
    }

    @Override
    public String visit(Name n) {
        if (n.kind == Name.Kind.FIELD) {
            // TODO: this->polje (objekti)
            throw new UnsupportedOperationException("TODO: polje " + n.name);
        }
        return cName(n.name);
    }

    @Override
    public String visit(Binary n) {
        if (n.type != null && n.type.kind == Type.Kind.STRING) {
            throw new IllegalStateException(
                    "Spajanje sa String-om van ispisa, semantika je trebalo da ga odbije");
        }
        // && i || su vec sekvencirani u C-u (i kratko spajanje mora da ostane)
        if (n.op.equals("&&") || n.op.equals("||")) {
            return "(" + expr(n.left) + " " + n.op + " " + expr(n.right) + ")";
        }
        List<String> prefix = new ArrayList<>();
        List<String> ops = ordered(List.of(n.left, n.right), prefix);
        return withPrefix(prefix, "(" + ops.get(0) + " " + n.op + " " + ops.get(1) + ")");
    }

    // Operand ide u zagrade da "-" i "-5" ne bi postali "--5"
    @Override
    public String visit(Unary n) {
        return "(" + n.op + "(" + expr(n.operand) + "))";
    }

    @Override
    public String visit(Cast n) {
        return "(" + cType(n.target.resolved) + ")("
                + expr(n.operand) + ")";
    }

    @Override
    public String visit(NullLit n) {
        return "NULL";
    }

    // ---------------------------------------------------------------------
    // POZIVI I ISPIS
    // Vracaju izraz bez ';'.
    // ---------------------------------------------------------------------

    @Override
    public String visit(MethodCall n) {
        return switch (n.kind) {
            case PRINT -> print(n.args.get(0), false);
            case PRINTLN -> n.args.isEmpty() ? "darmar_println()" : print(n.args.get(0), true);
            case DIRECT -> {
                if (n.method.isStatic) yield staticCall(n);
                // TODO: private instance metode i super.m() (objekti)
                throw new UnsupportedOperationException("TODO: DIRECT poziv instance metode");
            }
            // TODO: poziv preko vtable-a (objekti)
            case VIRTUAL -> throw new UnsupportedOperationException("TODO: VIRTUAL poziv");
        };
    }

    // f(a, b), Klasa.f(a, b), izraz.f(a, b) za staticku f.
    // Kod izraz.f() izraz se ipak izracunava zbog bocnih efekata (docs/ast.md).
    private String staticCall(MethodCall n) {
        List<String> prefix = new ArrayList<>();
        if (n.target != null && !(n.target instanceof Name t && t.kind == Name.Kind.CLASS)) {
            prefix.add("(void)(" + expr(n.target) + ")");
        }
        List<String> args = ordered(n.args, prefix, true);
        return withPrefix(prefix, methodName(n.method) + "(" + String.join(", ", args) + ")");
    }

    // Ispis jednog argumenta. Spajanje "a = " + a + ", b = " + b se razlaze na
    // niz poziva darmar_print_*, spojenih zarez-operatorom da ostane jedan izraz.
    // Java prvo izracuna ceo string pa ga ispise, pa ako neki deo ima bocni efekat
    // (npr. poziv koji i sam ispisuje), svi nestabilni delovi se prvo smeste u
    // privremene promenljive, a tek onda ispisuju.
    private String print(Expr arg, boolean newline) {
        List<Expr> parts = new ArrayList<>();
        flattenConcat(arg, parts);

        List<String> prefix = new ArrayList<>();
        List<String> codes;
        if (parts.size() > 1 && parts.stream().anyMatch(this::hasSideEffects)) {
            codes = new ArrayList<>();
            for (Expr p : parts) {
                if (isStable(p)) {
                    codes.add(unwrap(p));
                } else {
                    String t = newTemp(effectiveType(p));
                    prefix.add(t + " = " + expr(p));
                    codes.add(t);
                }
            }
        } else {
            codes = new ArrayList<>();
            for (Expr p : parts) codes.add(unwrap(p));
        }

        List<String> calls = new ArrayList<>(prefix);
        for (int i = 0; i < parts.size(); i++) {
            calls.add(printFunction(effectiveType(parts.get(i))) + "(" + codes.get(i) + ")");
        }
        if (newline) {
            calls.add("darmar_println()");
        }
        if (calls.size() == 1) {
            return calls.get(0);
        }
        return "(" + String.join(", ", calls) + ")";
    }

    // "x = " + 1 + 2 je ("x = " + 1) + 2, pa daje "x = 12";
    // 1 + 2 + "x" je (1 + 2) + "x": levi + je int i ostaje jedan deo, daje "3x".
    private static void flattenConcat(Expr e, List<Expr> out) {
        if (e instanceof Binary b && b.op.equals("+")
                && b.type != null && b.type.kind == Type.Kind.STRING) {
            flattenConcat(b.left, out);
            flattenConcat(b.right, out);
        } else {
            out.add(e);
        }
    }

    // ---------------------------------------------------------------------
    // OBJEKTI - SLEDECI KORAK (strukture, konstruktori, vtable)
    // ---------------------------------------------------------------------

    @Override
    public String visit(FieldDecl n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ConstructorDecl n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(SuperCtorCall n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ThisExpr n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(FieldAccess n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(NewExpr n) {
        throw new UnsupportedOperationException("TODO");
    }
}