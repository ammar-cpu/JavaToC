package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.FieldInfo;

import java.util.Set;

public class FieldDecl extends Node {
    // sintaksa
    public final Set<Modifier> modifiers;
    public final TypeNode type;
    public final String name;
    public final Expr init;              // null ako nema inicijalizatora

    // popunjava semantika
    public FieldInfo info;

    public FieldDecl(int line, int column, Set<Modifier> modifiers, TypeNode type, String name, Expr init) {
        super(line, column);
        this.modifiers = modifiers;
        this.type = type;
        this.name = name;
        this.init = init;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
