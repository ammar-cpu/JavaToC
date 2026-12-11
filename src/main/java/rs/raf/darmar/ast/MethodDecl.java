package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.MethodInfo;

import java.util.List;
import java.util.Set;

public class MethodDecl extends Node {
    // sintaksa
    public final Set<Modifier> modifiers;
    public final TypeNode returnType;    // za void: TypeNode sa imenom "void"
    public final String name;
    public final List<Param> params;
    public final Block body;

    // popunjava semantika
    public MethodInfo info;

    public MethodDecl(int line, int column, Set<Modifier> modifiers, TypeNode returnType,
                      String name, List<Param> params, Block body) {
        super(line, column);
        this.modifiers = modifiers;
        this.returnType = returnType;
        this.name = name;
        this.params = params;
        this.body = body;
    }

    public boolean isStatic()  { return modifiers.contains(Modifier.STATIC); }
    public boolean isPrivate() { return modifiers.contains(Modifier.PRIVATE); }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
