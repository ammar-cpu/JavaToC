package rs.raf.darmar.ast;

public class IntLit extends Expr {
    public final int value;

    public IntLit(int line, int column, int value) {
        super(line, column);
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
