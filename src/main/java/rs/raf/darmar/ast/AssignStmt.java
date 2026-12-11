package rs.raf.darmar.ast;

public class AssignStmt extends Stmt {
    public final Expr target;
    public final String op;
    public final Expr value;

    public AssignStmt(int line, int column, Expr target, String op, Expr value) {
        super(line, column);
        this.target = target;
        this.op = op;
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
