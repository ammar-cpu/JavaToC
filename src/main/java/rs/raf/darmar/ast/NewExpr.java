package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.MethodInfo;

import java.util.List;

public class NewExpr extends Expr {
    // sintaksa
    public final String className;
    public final List<Expr> args;

    // popunjava semantika
    public ClassInfo cls;
    public MethodInfo ctor;              // izabrani konstruktor

    public NewExpr(int line, int column, String className, List<Expr> args) {
        super(line, column);
        this.className = className;
        this.args = args;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
