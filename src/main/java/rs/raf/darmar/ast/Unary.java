package rs.raf.darmar.ast;

public class Unary extends Expr {
    public final String op;
    public final Expr operand;

    public Unary(int line, int column, String op, Expr operand) {
        super(line, column);
        this.op = op;
        this.operand = operand;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
