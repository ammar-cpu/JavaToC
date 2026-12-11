package rs.raf.darmar.semantic;


public final class Type {
    public enum Kind { INT, DOUBLE, BOOLEAN, VOID, NULL, STRING, CLASS }

    public static final Type INT     = new Type(Kind.INT, null);
    public static final Type DOUBLE  = new Type(Kind.DOUBLE, null);
    public static final Type BOOLEAN = new Type(Kind.BOOLEAN, null);
    public static final Type VOID    = new Type(Kind.VOID, null);
    public static final Type NULL    = new Type(Kind.NULL, null);
    public static final Type STRING  = new Type(Kind.STRING, null);

    public final Kind kind;
    public final ClassInfo cls;          // samo za CLASS, inace null

    Type(Kind kind, ClassInfo cls) {     // klase prave svoj Type u ClassInfo
        this.kind = kind;
        this.cls = cls;
    }

    public boolean isNumeric()   { return kind == Kind.INT || kind == Kind.DOUBLE; }
    public boolean isReference() { return kind == Kind.CLASS || kind == Kind.NULL; }

    public boolean isAssignableTo(Type target) {
        if (this == target) return true;
        if (kind == Kind.INT && target.kind == Kind.DOUBLE) return true;
        if (kind == Kind.NULL && target.kind == Kind.CLASS) return true;
        return kind == Kind.CLASS && target.kind == Kind.CLASS && cls.isSubclassOf(target.cls);
    }

    @Override
    public String toString() {
        return switch (kind) {
            case INT -> "int";
            case DOUBLE -> "double";
            case BOOLEAN -> "boolean";
            case VOID -> "void";
            case NULL -> "null";
            case STRING -> "String";
            case CLASS -> cls.name;
        };
    }
}
