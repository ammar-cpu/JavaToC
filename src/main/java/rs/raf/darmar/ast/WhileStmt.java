package rs.raf.darmar.ast;

public class WhileStmt extends Stmt {
    public final Expr cond;
    public final Stmt body;

    public WhileStmt(int line, int column, Expr cond, Stmt body) {
        super(line, column);
        this.cond = cond;
        this.body = body;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
