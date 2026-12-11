package rs.raf.darmar.ast;

public class IfStmt extends Stmt {
    public final Expr cond;
    public final Stmt thenStmt;
    public final Stmt elseStmt;          // null ako nema else

    public IfStmt(int line, int column, Expr cond, Stmt thenStmt, Stmt elseStmt) {
        super(line, column);
        this.cond = cond;
        this.thenStmt = thenStmt;
        this.elseStmt = elseStmt;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
