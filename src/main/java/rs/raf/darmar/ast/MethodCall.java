package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.MethodInfo;

import java.util.List;


public class MethodCall extends Expr {
    public enum Kind { VIRTUAL, DIRECT, PRINT, PRINTLN }

    // sintaksa
    public final Expr target;
    public final boolean onSuper;
    public final String name;
    public final List<Expr> args;

    // popunjava semantika
    public MethodInfo method;
    public Kind kind;

    public MethodCall(int line, int column, Expr target, boolean onSuper, String name, List<Expr> args) {
        super(line, column);
        this.target = target;
        this.onSuper = onSuper;
        this.name = name;
        this.args = args;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
