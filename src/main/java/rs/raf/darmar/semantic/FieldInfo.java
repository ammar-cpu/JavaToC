package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.FieldDecl;

/** Instance polje (staticka polja nisu podrzana). */
public class FieldInfo {
    public final String name;
    public final Type type;
    public final ClassInfo owner;        // klasa u kojoj je deklarisano
    public final boolean isPrivate;
    public final FieldDecl decl;

    public FieldInfo(String name, Type type, ClassInfo owner, boolean isPrivate, FieldDecl decl) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.isPrivate = isPrivate;
        this.decl = decl;
    }

    @Override public String toString() { return owner.name + "." + name; }
}
