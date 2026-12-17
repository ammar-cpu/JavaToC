package rs.raf.darmar.codegen;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.*;

import java.util.Set;

public class CGenerator implements AstVisitor<String> {

    // Rezervisane reci i imena iz C-a / runtime-a koja ne smeju da se pojave
    // kao imena promenljivih u generisanom kodu
    private static final Set<String> C_RESERVED = Set.of(
            "auto", "break", "case", "char", "const", "continue", "default",
            "do", "double", "else", "enum", "extern", "float", "for", "goto",
            "if", "inline", "int", "long", "register", "restrict", "return",
            "short", "signed", "sizeof", "static", "struct", "switch",
            "typedef", "union", "unsigned", "void", "volatile", "while",
            "_Bool", "_Complex", "_Imaginary",
            "main", "int32_t", "NULL"
    );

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
    private String methodName(String owner, String method) {
        return owner + "__" + method;
    }

    // IMPLICITNA KONVERZIJA
    // Semantika upisuje implicitTo kad se izraz pretvara u drugi tip
    // (int -> double, kasnije i potklasa -> nadklasa), generator samo dodaje kast.
    // Svaki izraz se generise preko ove metode, a ne direktno sa accept.
    private String expr(Expr e) {
        String code = e.accept(this);
        if (e.implicitTo == null) {
            return code;
        }
        return "(" + cType(e.implicitTo) + ")(" + code + ")";
    }

    // PROGRAM
    @Override
    public String visit(Program n) {
        StringBuilder sb = new StringBuilder();

        sb.append("#include \"darmar_rt.h\"\n\n");

        for (ClassDecl c : n.classes) {
            sb.append(c.accept(this));
            sb.append("\n");
        }

        sb.append("int main(void) {\n");
        sb.append("    ").append(methodName(findMainClass(n), "main")).append("();\n");
        sb.append("    return 0;\n");
        sb.append("}\n");

        return sb.toString();
    }

    // Klasa koja sadrzi metodu main; ako je nema, uzima se prva klasa
    private String findMainClass(Program n) {
        for (ClassDecl c : n.classes) {
            for (MethodDecl m : c.methods) {
                if (m.name.equals("main")) {
                    return c.name;
                }
            }
        }

        if (n.classes.isEmpty()) {
            throw new IllegalStateException("Program nema nijednu klasu");
        }

        return n.classes.get(0).name;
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
    @Override
    public String visit(MethodDecl n) {
        String name = methodName(n.info.owner.name, n.name);

        // TODO: povratni tip i parametri za ostale metode (test 04)
        return "void " + name + "(void) " + n.body.accept(this);
    }

    // BLOCK
    @Override
    public String visit(Block n) {
        StringBuilder sb = new StringBuilder();

        sb.append("{\n");

        for (Stmt stmt : n.stmts) {
            sb.append(stmt.accept(this));
        }

        sb.append("}\n");

        return sb.toString();
    }

    // VARIABLE DECLARATION
    @Override
    public String visit(VarDeclStmt n) {
        StringBuilder sb = new StringBuilder();

        sb.append(cType(n.info.type));
        sb.append(" ");
        sb.append(cName(n.name));

        if (n.init != null) {
            sb.append(" = ");
            sb.append(expr(n.init));
        }

        sb.append(";\n");

        return sb.toString();
    }

    // ASSIGNMENT
    @Override
    public String visit(AssignStmt n) {
        return n.target.accept(this)
                + " " + n.op + " "
                + expr(n.value)
                + ";\n";
    }

    // INCREMENT / DECREMENT
    @Override
    public String visit(IncDecStmt n) {
        return n.target.accept(this)
                + n.op
                + ";\n";
    }

    // EXPRESSION STATEMENT
    // Izrazi ne nose ';' - dodaje ga iskaz
    @Override
    public String visit(ExprStmt n) {
        return n.expr.accept(this) + ";\n";
    }

    // INTEGER
    @Override
    public String visit(IntLit n) {
        return String.valueOf(n.value);
    }

    // DOUBLE
    @Override
    public String visit(DoubleLit n) {
        return Double.toString(n.value);
    }

    // BOOLEAN
    @Override
    public String visit(BoolLit n) {
        return n.value ? "1" : "0";
    }

    // STRING
    @Override
    public String visit(StringLit n) {
        String s = n.value;

        s = s.replace("\\", "\\\\");
        s = s.replace("\"", "\\\"");
        s = s.replace("\n", "\\n");
        s = s.replace("\t", "\\t");
        s = s.replace("\r", "\\r");

        return "\"" + s + "\"";
    }

    // NAME
    @Override
    public String visit(Name n) {
        return cName(n.name);
    }

    // BINARY
    @Override
    public String visit(Binary n) {
        return "("
                + expr(n.left)
                + " " + n.op + " "
                + expr(n.right)
                + ")";
    }

    // UNARY
    // Operand ide u zagrade da "-" i "-5" ne bi postali "--5"
    @Override
    public String visit(Unary n) {
        return "(" + n.op + "(" + expr(n.operand) + "))";
    }

    // CAST
    @Override
    public String visit(Cast n) {
        return "(" + cType(n.target.resolved) + ")("
                + expr(n.operand) + ")";
    }

    // METHOD CALL
    // Vraca izraz bez ';'. println sa argumentom koristi zarez-operator
    // da bi ostao jedan izraz.
    @Override
    public String visit(MethodCall n) {

        if (n.kind == MethodCall.Kind.PRINTLN) {
            if (n.args.isEmpty()) {
                return "darmar_println()";
            }

            Expr arg = n.args.get(0);

            return "(" + printFunction(arg.type)
                    + "(" + expr(arg) + "), "
                    + "darmar_println())";
        }

        if (n.kind == MethodCall.Kind.PRINT) {
            Expr arg = n.args.get(0);

            return printFunction(arg.type)
                    + "(" + expr(arg) + ")";
        }

        throw new UnsupportedOperationException(
                "Nepodrzan poziv metode: " + n.kind
        );
    }

    // OSTALE METODE - ZA SLEDECE TESTOVE

    @Override
    public String visit(FieldDecl n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ConstructorDecl n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(Param n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(TypeNode n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(IfStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(WhileStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ForStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(BreakStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ContinueStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(ReturnStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(SuperCtorCall n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(NullLit n) {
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