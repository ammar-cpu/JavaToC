package rs.raf.darmar.ast;

public class NullLit extends Expr {
    public NullLit(int line, int column) { super(line, column); }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
