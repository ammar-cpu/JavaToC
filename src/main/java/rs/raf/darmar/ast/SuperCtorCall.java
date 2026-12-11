package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.MethodInfo;

import java.util.List;

public class SuperCtorCall extends Stmt {
    // sintaksa
    public final List<Expr> args;

    // popunjava semantika: izabrani konstruktor roditelja
    public MethodInfo ctor;

    public SuperCtorCall(int line, int column, List<Expr> args) {
        super(line, column);
        this.args = args;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
