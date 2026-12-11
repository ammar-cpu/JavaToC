package rs.raf.darmar.ast;

import java.util.List;

public class AstPrinter implements AstVisitor<String> {
    private int depth = 0;

    private String line(String text) {
        return "  ".repeat(depth) + text + "\n";
    }

    private String node(String title, Node... children) {
        StringBuilder sb = new StringBuilder(line(title));
        depth++;
        for (Node c : children) if (c != null) sb.append(c.accept(this));
        depth--;
        return sb.toString();
    }

    private String list(String title, List<? extends Node> items) {
        if (items.isEmpty()) return "";
        return node(title, items.toArray(new Node[0]));
    }

    private String withType(String title, Expr e) {
        String s = title;
        if (e.type != null) s += " : " + e.type;
        if (e.implicitTo != null) s += "  -> " + e.implicitTo;
        return s;
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\t", "\\t").replace("\"", "\\\"");
    }

    @Override public String visit(Program n) {
        return node("Program " + n.file, n.classes.toArray(new Node[0]));
    }

    @Override public String visit(ClassDecl n) {
        StringBuilder sb = new StringBuilder(line("Class " + n.name
                + (n.superName != null ? " extends " + n.superName : "")));
        depth++;
        for (FieldDecl f : n.fields) sb.append(f.accept(this));
        for (ConstructorDecl c : n.constructors) sb.append(c.accept(this));
        for (MethodDecl m : n.methods) sb.append(m.accept(this));
        depth--;
        return sb.toString();
    }

    @Override public String visit(FieldDecl n) {
        return node("Field " + n.modifiers + " " + n.type.name + " " + n.name, n.init);
    }

    @Override public String visit(ConstructorDecl n) {
        StringBuilder sb = new StringBuilder(line("Constructor " + n.name
                + (n.synthetic ? " (podrazumevani)" : "")));
        depth++;
        sb.append(list("Params", n.params));
        if (n.superCall != null) sb.append(n.superCall.accept(this));
        sb.append(n.body.accept(this));
        depth--;
        return sb.toString();
    }

    @Override public String visit(MethodDecl n) {
        StringBuilder sb = new StringBuilder(line("Method " + n.modifiers + " "
                + n.returnType.name + " " + n.name));
        depth++;
        sb.append(list("Params", n.params));
        sb.append(n.body.accept(this));
        depth--;
        return sb.toString();
    }

    @Override public String visit(Param n)    { return line(n.type.name + " " + n.name); }
    @Override public String visit(TypeNode n) { return line("Type " + n.name); }


    @Override public String visit(Block n) {
        return node("Block", n.stmts.toArray(new Node[0]));
    }

    @Override public String visit(VarDeclStmt n) {
        return node("VarDecl " + n.type.name + " " + n.name, n.init);
    }

    @Override public String visit(AssignStmt n)   { return node("Assign " + n.op, n.target, n.value); }
    @Override public String visit(IncDecStmt n)   { return node("IncDec " + n.op, n.target); }
    @Override public String visit(IfStmt n)       { return node("If", n.cond, n.thenStmt, n.elseStmt); }
    @Override public String visit(WhileStmt n)    { return node("While", n.cond, n.body); }
    @Override public String visit(ForStmt n)      { return node("For", n.init, n.cond, n.update, n.body); }
    @Override public String visit(BreakStmt n)    { return line("Break"); }
    @Override public String visit(ContinueStmt n) { return line("Continue"); }
    @Override public String visit(ReturnStmt n)   { return node("Return", n.value); }
    @Override public String visit(ExprStmt n)     { return node("ExprStmt", n.expr); }

    @Override public String visit(SuperCtorCall n) {
        return node("SuperCtorCall" + (n.ctor != null ? " -> " + n.ctor : ""),
                n.args.toArray(new Node[0]));
    }


    @Override public String visit(IntLit n)    { return line(withType("Int " + n.value, n)); }
    @Override public String visit(DoubleLit n) { return line(withType("Double " + n.value, n)); }
    @Override public String visit(BoolLit n)   { return line(withType("Bool " + n.value, n)); }
    @Override public String visit(StringLit n) { return line(withType("String \"" + escape(n.value) + "\"", n)); }
    @Override public String visit(NullLit n)   { return line(withType("Null", n)); }
    @Override public String visit(ThisExpr n)  { return line(withType("This", n)); }

    @Override public String visit(Name n) {
        String s = "Name " + n.name;
        if (n.kind != null) s += " [" + n.kind + (n.field != null ? " " + n.field : "") + "]";
        return line(withType(s, n));
    }

    @Override public String visit(FieldAccess n) {
        return node(withType("FieldAccess ." + n.name, n), n.target);
    }

    @Override public String visit(MethodCall n) {
        String s = "Call " + (n.onSuper ? "super." : "") + n.name;
        if (n.kind != null) s += " [" + n.kind + (n.method != null ? " " + n.method : "") + "]";
        StringBuilder sb = new StringBuilder(line(withType(s, n)));
        depth++;
        if (n.target != null) sb.append(node("target", n.target));
        sb.append(list("args", n.args));
        depth--;
        return sb.toString();
    }

    @Override public String visit(NewExpr n) {
        return node(withType("New " + n.className, n), n.args.toArray(new Node[0]));
    }

    @Override public String visit(Unary n)  { return node(withType("Unary " + n.op, n), n.operand); }
    @Override public String visit(Binary n) { return node(withType("Binary " + n.op, n), n.left, n.right); }
    @Override public String visit(Cast n)   { return node(withType("Cast " + n.target.name, n), n.operand); }
}
