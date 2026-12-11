package rs.raf.darmar.ast;

public class DoubleLit extends Expr {
    public final double value;

    public DoubleLit(int line, int column, double value) {
        super(line, column);
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
