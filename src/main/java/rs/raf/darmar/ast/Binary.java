package rs.raf.darmar.ast;

public class Binary extends Expr {
    public final String op;
    public final Expr left, right;

    public Binary(int line, int column, String op, Expr left, Expr right) {
        super(line, column);
        this.op = op;
        this.left = left;
        this.right = right;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
