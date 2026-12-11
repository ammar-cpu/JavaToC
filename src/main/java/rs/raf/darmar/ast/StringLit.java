package rs.raf.darmar.ast;

public class StringLit extends Expr {
    public final String value;

    public StringLit(int line, int column, String value) {
        super(line, column);
        this.value = value;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
