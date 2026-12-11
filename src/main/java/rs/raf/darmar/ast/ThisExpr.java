package rs.raf.darmar.ast;

public class ThisExpr extends Expr {
    public ThisExpr(int line, int column) { super(line, column); }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
