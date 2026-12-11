package rs.raf.darmar.ast;

public class IncDecStmt extends Stmt {
    public final Expr target;
    public final String op;

    public IncDecStmt(int line, int column, Expr target, String op) {
        super(line, column);
        this.target = target;
        this.op = op;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
