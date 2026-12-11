package rs.raf.darmar.ast;

public class Cast extends Expr {
    public final TypeNode target;
    public final Expr operand;

    public Cast(int line, int column, TypeNode target, Expr operand) {
        super(line, column);
        this.target = target;
        this.operand = operand;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
