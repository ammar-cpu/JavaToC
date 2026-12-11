package rs.raf.darmar.ast;

public class BreakStmt extends Stmt {
    public BreakStmt(int line, int column) { super(line, column); }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
