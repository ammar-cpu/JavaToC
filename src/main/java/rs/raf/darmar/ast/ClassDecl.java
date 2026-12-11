package rs.raf.darmar.ast;

import rs.raf.darmar.semantic.ClassInfo;

import java.util.List;


public class ClassDecl extends Node {
    // sintaksa
    public final String name;
    public final String superName;                   // null ako nema extends
    public final List<FieldDecl> fields;
    public final List<ConstructorDecl> constructors; // semantika dodaje podrazumevani ako je prazno
    public final List<MethodDecl> methods;

    // popunjava semantika (ClassCollector)
    public ClassInfo info;

    public ClassDecl(int line, int column, String name, String superName,
                     List<FieldDecl> fields, List<ConstructorDecl> constructors, List<MethodDecl> methods) {
        super(line, column);
        this.name = name;
        this.superName = superName;
        this.fields = fields;
        this.constructors = constructors;
        this.methods = methods;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
