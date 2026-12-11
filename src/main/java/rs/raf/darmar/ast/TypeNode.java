package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.Type;

public class TypeNode extends Node {
    // sintaksa
    public final String name;

    // popunjava semantika
    public Type resolved;

    public TypeNode(int line, int column, String name) {
        super(line, column);
        this.name = name;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
