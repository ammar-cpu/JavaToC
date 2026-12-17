package rs.raf.darmar.codegen;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.*;

public class CGenerator implements AstVisitor<String> {

    public String generate(Program program) {
        return program.accept(this);
    }

    // Java tip u C tip
    private String cType(Type t) {
        return switch (t.kind) {
            case INT -> "int32_t";
            case DOUBLE -> "double";
            case BOOLEAN -> "int";
            case VOID -> "void";
            default -> throw new UnsupportedOperationException(
                    "Nepodrzan tip: " + t.kind
            );
        };
    }

    // runtime funkcija koja ispisuje vrednost tog tipa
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

    @Override
    public String visit(Program n) {
        StringBuilder sb = new StringBuilder();

        sb.append("#include \"darmar_rt.h\"\n\n");

        for (ClassDecl c : n.classes) {
            sb.append(c.accept(this));
            sb.append("\n");
        }

        String imeKlase = n.classes.get(0).name;

        sb.append("int main(void) {\n");
        sb.append("    ").append(imeKlase).append("__main();\n");
        sb.append("    return 0;\n");
        sb.append("}\n");

        return sb.toString();
    }

    @Override
    public String visit(ClassDecl n) {
        StringBuilder sb = new StringBuilder();

        for (MethodDecl m : n.methods) {
            sb.append(m.accept(this));
            sb.append("\n");
        }

        return sb.toString();
    }

    @Override
    public String visit(MethodDecl n) {
        String ime = n.info.owner.name + "__" + n.name;

        // TODO: povratni tip i parametri za ostale metode (test 04)
        return "void " + ime + "(void) " + n.body.accept(this);
    }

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

    @Override
    public String visit(ExprStmt n) {
        return n.expr.accept(this) + ";\n";             // izraz nikad ne vraca ;, dodaje ga naredba
    }

    @Override
    public String visit(IntLit n) {
        return String.valueOf(n.value);
    }

    @Override
    public String visit(Binary n) {
        return "("
                + n.left.accept(this)
                + " " + n.op + " "
                + n.right.accept(this)
                + ")";
    }

    @Override
    public String visit(MethodCall n) {

        if (n.kind == MethodCall.Kind.PRINTLN) {

            if (n.args.isEmpty()) {
                return "darmar_println()";
            }

            Expr arg = n.args.get(0);

            return printFunction(arg.type)
                    + "(" + arg.accept(this) + "); "
                    + "darmar_println()";
        }

        if (n.kind == MethodCall.Kind.PRINT) {

            Expr arg = n.args.get(0);

            return printFunction(arg.type)
                    + "(" + arg.accept(this) + ")";
        }

        throw new UnsupportedOperationException(
                "Nepodrzan poziv metode: " + n.kind
        );
    }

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
    public String visit(VarDeclStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(AssignStmt n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(IncDecStmt n) {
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
    public String visit(DoubleLit n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(BoolLit n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(StringLit n) {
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
    public String visit(Name n) {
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

    @Override
    public String visit(Unary n) {
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public String visit(Cast n) {
        throw new UnsupportedOperationException("TODO");
    }
}