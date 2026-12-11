package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.VarInfo;

public class Param extends Node {
    // sintaksa
    public final TypeNode type;
    public final String name;

    // popunjava semantika
    public VarInfo info;

    public Param(int line, int column, TypeNode type, String name) {
        super(line, column);
        this.type = type;
        this.name = name;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
