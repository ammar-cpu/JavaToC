package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.Type;

public abstract class Expr extends Node {
    // popunjava semantika
    public Type type;
    public Type implicitTo;

    protected Expr(int line, int column) { super(line, column); }
}
