package rs.raf.darmar.ast;

public class ForStmt extends Stmt {
    public final Stmt init;
    public final Expr cond;
    public final Stmt update;
    public final Stmt body;

    public ForStmt(int line, int column, Stmt init, Expr cond, Stmt update, Stmt body) {
        super(line, column);
        this.init = init;
        this.cond = cond;
        this.update = update;
        this.body = body;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
