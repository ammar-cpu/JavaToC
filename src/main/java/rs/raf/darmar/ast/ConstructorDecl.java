package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.MethodInfo;

import java.util.List;
import java.util.Set;

public class ConstructorDecl extends Node {
    // sintaksa
    public final Set<Modifier> modifiers;
    public final String name;
    public final List<Param> params;
    public SuperCtorCall superCall;      // null ako nije napisan; semantika dopunjuje
    public final Block body;
    public final boolean synthetic;      // true za podrazumevani konstruktor

    // popunjava semantika
    public MethodInfo info;

    public ConstructorDecl(int line, int column, Set<Modifier> modifiers, String name,
                           List<Param> params, SuperCtorCall superCall, Block body, boolean synthetic) {
        super(line, column);
        this.modifiers = modifiers;
        this.name = name;
        this.params = params;
        this.superCall = superCall;
        this.body = body;
        this.synthetic = synthetic;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
