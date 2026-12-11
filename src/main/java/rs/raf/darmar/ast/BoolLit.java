package rs.raf.darmar.ast;

public class BoolLit extends Expr {
    public final boolean value;

    public BoolLit(int line, int column, boolean value) {
        super(line, column);
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
