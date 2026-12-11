package rs.raf.darmar.ast;

public class ReturnStmt extends Stmt {
    public final Expr value;             // null za "return;"

    public ReturnStmt(int line, int column, Expr value) {
        super(line, column);
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
