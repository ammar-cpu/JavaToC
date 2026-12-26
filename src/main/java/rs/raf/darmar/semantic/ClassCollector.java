package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.error.CompileError;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Prvi prolaz: klase, polja i potpisi metoda, bez ulaska u tela. */
public class ClassCollector {
    private final Program program;
    private final Map<String, ClassInfo> classes = new LinkedHashMap<>();   // redosled deklaracije

    public ClassCollector(Program program) {
        this.program = program;
    }

    public Map<String, ClassInfo> collect() {
        // prvo sva imena, jer klasa sme da se koristi pre deklaracije
        for (ClassDecl c : program.classes) {
            // sakrile bi String iz potpisa main i System iz ispisa
            if (c.name.equals("String") || c.name.equals("System"))
                throw error(c, "klasa ne moze da se zove " + c.name);
            c.info = new ClassInfo(c.name, c);
            if (classes.put(c.name, c.info) != null) throw error(c, "klasa " + c.name + " vec postoji");
        }
        for (ClassDecl c : program.classes) {
            for (FieldDecl f : c.fields) addField(c.info, f);
            for (ConstructorDecl k : c.constructors) addConstructor(c.info, k);
            for (MethodDecl m : c.methods) addMethod(c.info, m);
        }
        checkMain();
        return classes;
    }

    private void addField(ClassInfo cls, FieldDecl f) {
        if (f.modifiers.contains(Modifier.STATIC)) throw error(f, "staticka polja nisu podrzana");
        f.info = new FieldInfo(f.name, resolve(f.type, classes, program.file), cls,
                f.modifiers.contains(Modifier.PRIVATE), f);
        if (cls.fields.put(f.name, f.info) != null)
            throw error(f, "polje " + f.name + " vec postoji u klasi " + cls);
    }

    private void addConstructor(ClassInfo cls, ConstructorDecl k) {
        k.info = new MethodInfo(k.name, cls, paramTypes(k.params), Type.VOID,
                false, k.modifiers.contains(Modifier.PRIVATE), true, k);
        for (MethodInfo other : cls.constructors)
            if (other.sameParams(k.info)) throw error(k, "konstruktor " + k.info + " vec postoji");
        cls.constructors.add(k.info);
    }

    private void addMethod(ClassInfo cls, MethodDecl m) {
        // args se ne koristi, pa main nema parametre
        List<Type> params = isMain(m) ? List.of() : paramTypes(m.params);
        m.info = new MethodInfo(m.name, cls, params, resolve(m.returnType, classes, program.file),
                m.isStatic(), m.isPrivate(), false, m);
        for (MethodInfo other : cls.methods)
            if (other.name.equals(m.name) && other.sameParams(m.info))
                throw error(m, "metoda " + m.info + " vec postoji");
        cls.methods.add(m.info);
    }

    private List<Type> paramTypes(List<Param> params) {
        List<Type> out = new ArrayList<>();
        for (Param p : params) out.add(resolve(p.type, classes, program.file));
        return out;
    }

    // java Ulaz.java pokrece prvu klasu u fajlu
    private void checkMain() {
        MethodDecl main = null;
        for (ClassDecl c : program.classes) {
            for (MethodDecl m : c.methods) {
                if (!isMain(m)) continue;
                if (main != null) throw error(m, "main vec postoji u klasi " + main.info.owner);
                if (c != program.classes.get(0)) throw error(c, "klasa sa main mora biti prva u fajlu");
                main = m;
            }
        }
        if (main == null) throw error(program, "program nema metodu main");
    }

    // AstBuilder dozvoljava tip "String[]" samo u main
    static boolean isMain(MethodDecl m) {
        return m.params.size() == 1 && m.params.get(0).type.name.equals("String[]");
    }

    // koristi ga i TypeChecker, za lokalne promenljive i kast
    static Type resolve(TypeNode t, Map<String, ClassInfo> classes, String file) {
        t.resolved = switch (t.name) {
            case "int" -> Type.INT;
            case "double" -> Type.DOUBLE;
            case "boolean" -> Type.BOOLEAN;
            case "void" -> Type.VOID;
            case "String" -> throw new CompileError(file, t.line, t.column, "String je dozvoljen samo u ispisu");
            default -> {
                ClassInfo cls = classes.get(t.name);
                if (cls == null) throw new CompileError(file, t.line, t.column, "nepoznat tip " + t.name);
                yield cls.type;
            }
        };
        return t.resolved;
    }

    private CompileError error(Node n, String message) {
        return new CompileError(program.file, n.line, n.column, message);
    }
}
