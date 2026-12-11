package rs.raf.darmar.ast;

public class ExprStmt extends Stmt {
    public final Expr expr;

    public ExprStmt(int line, int column, Expr expr) {
        super(line, column);
        this.expr = expr;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
