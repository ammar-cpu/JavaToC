package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.FieldInfo;
import rs.raf.darmar.semantic.VarInfo;

public class Name extends Expr {
    public enum Kind { LOCAL, PARAM, FIELD, CLASS }

    // sintaksa
    public final String name;
    public boolean inParens;             // (x), ime klase u Javi ne sme u zagrade

    // popunjava semantika
    public Kind kind;
    public VarInfo var;
    public FieldInfo field;
    public ClassInfo cls;

    public Name(int line, int column, String name) {
        super(line, column);
        this.name = name;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
