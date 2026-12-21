package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.MethodDecl;
import rs.raf.darmar.ast.Node;

import java.util.List;
import java.util.stream.Collectors;


public class MethodInfo {
    public final String name;            // za konstruktor: ime klase
    public final ClassInfo owner;        // klasa u kojoj je deklarisana
    public final List<Type> paramTypes;
    public final Type returnType;        // Type.VOID za void i za konstruktore
    public final boolean isStatic;
    public final boolean isPrivate;
    public final boolean isConstructor;
    public final Node decl;              // MethodDecl ili ConstructorDecl

    public MethodInfo overrides;

    public MethodInfo(String name, ClassInfo owner, List<Type> paramTypes, Type returnType,
                      boolean isStatic, boolean isPrivate, boolean isConstructor, Node decl) {
        this.name = name;
        this.owner = owner;
        this.paramTypes = paramTypes;
        this.returnType = returnType;
        this.isStatic = isStatic;
        this.isPrivate = isPrivate;
        this.isConstructor = isConstructor;
        this.decl = decl;
    }

    public boolean isVirtual() {
        return !isStatic && !isPrivate && !isConstructor;
    }

    // main ima args u Javi, a ovde praznu listu parametara
    public boolean isMain() {
        return decl instanceof MethodDecl m && ClassCollector.isMain(m);
    }

    public boolean sameParams(MethodInfo other) {
        return paramTypes.equals(other.paramTypes);  // Type se poredi sa ==, pa equals radi
    }

    @Override
    public String toString() {
        return owner.name + "." + name + "("
                + paramTypes.stream().map(Type::toString).collect(Collectors.joining(", ")) + ")";
    }
}
