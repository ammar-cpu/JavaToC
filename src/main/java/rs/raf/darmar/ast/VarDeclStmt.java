package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.VarInfo;

public class VarDeclStmt extends Stmt {
    // sintaksa
    public final TypeNode type;
    public final String name;
    public final Expr init;              // null ako nema inicijalizatora

    // popunjava semantika
    public VarInfo info;

    public VarDeclStmt(int line, int column, TypeNode type, String name, Expr init) {
        super(line, column);
        this.type = type;
        this.name = name;
        this.init = init;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
