package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.FieldInfo;

public class FieldAccess extends Expr {
    // sintaksa
    public final Expr target;
    public final String name;

    // popunjava semantika
    public FieldInfo field;

    public FieldAccess(int line, int column, Expr target, String name) {
        super(line, column);
        this.target = target;
        this.name = name;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
