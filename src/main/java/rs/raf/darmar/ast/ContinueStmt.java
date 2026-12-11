package rs.raf.darmar.ast;

public class ContinueStmt extends Stmt {
    public ContinueStmt(int line, int column) { super(line, column); }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
