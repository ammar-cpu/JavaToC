package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.Node;

public class VarInfo {
    public final String name;
    public final Type type;
    public final boolean isParam;
    public final Node decl;              // VarDeclStmt ili Param

    public VarInfo(String name, Type type, boolean isParam, Node decl) {
        this.name = name;
        this.type = type;
        this.isParam = isParam;
        this.decl = decl;
    }

    @Override public String toString() { return name; }
}
