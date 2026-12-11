package rs.raf.darmar.ast;

import java.util.List;

public class Program extends Node {
    public final String file;              // ime ulaznog fajla, za CompileError
    public final List<ClassDecl> classes;

    public Program(int line, int column, String file, List<ClassDecl> classes) {
        super(line, column);
        this.file = file;
        this.classes = classes;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
