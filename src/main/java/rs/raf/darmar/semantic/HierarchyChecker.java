package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.error.CompileError;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Drugi prolaz: roditelji, ciklusi, redefinisanje i podrazumevani konstruktori. */
public class HierarchyChecker {
    private final Program program;
    private final Map<String, ClassInfo> classes;

    public HierarchyChecker(Program program, Map<String, ClassInfo> classes) {
        this.program = program;
        this.classes = classes;
    }

    public void check() {
        for (ClassDecl c : program.classes) {
            if (c.superName == null) continue;
            c.info.parent = classes.get(c.superName);
            if (c.info.parent == null) throw error(c, "nepoznata klasa " + c.superName);
        }
        // pre svega sto ide uz lanac roditelja, jer se na ciklusu vrti zauvek
        for (ClassDecl c : program.classes) checkCycle(c.info);

        for (ClassDecl c : program.classes) {
            if (c.constructors.isEmpty()) addDefaultConstructor(c);
            for (MethodInfo m : c.info.methods) checkOverride(m);
        }
    }

    private void checkCycle(ClassInfo cls) {
        Set<ClassInfo> seen = new HashSet<>();
        for (ClassInfo c = cls; c != null; c = c.parent)
            if (!seen.add(c)) throw error(c.decl, "klasa " + c + " nasledjuje samu sebe");
    }

    private void addDefaultConstructor(ClassDecl c) {
        ConstructorDecl k = new ConstructorDecl(c.line, c.column, EnumSet.noneOf(Modifier.class), c.name,
                List.of(), null, new Block(c.line, c.column, new ArrayList<>()), true);
        k.info = new MethodInfo(c.name, c.info, List.of(), Type.VOID, false, false, true, k);
        c.constructors.add(k);
        c.info.constructors.add(k.info);
    }

    private void checkOverride(MethodInfo m) {
        MethodInfo base = inherited(m);
        if (base == null) return;
        if (m.isStatic || base.isStatic)
            throw error(m.decl, "metoda " + m + " ne moze da redefinise " + base + ", static nije dozvoljen");
        if (m.returnType != base.returnType)
            throw error(m.decl, "metoda " + m + " mora da vraca " + base.returnType + " kao " + base);
        if (access(m) < access(base))
            throw error(m.decl, "metoda " + m + " suzava pristup u odnosu na " + base);
        m.overrides = base;
    }

    // najbliza metoda predaka sa istim potpisom, private se ne nasledjuje
    private MethodInfo inherited(MethodInfo m) {
        if (m.isMain()) return null;
        for (ClassInfo c = m.owner.parent; c != null; c = c.parent)
            for (MethodInfo b : c.methods)
                if (!b.isPrivate && !b.isMain() && b.name.equals(m.name) && b.sameParams(m)) return b;
        return null;
    }

    // private < bez modifikatora < public
    private static int access(MethodInfo m) {
        if (m.isPrivate) return 0;
        return ((MethodDecl) m.decl).modifiers.contains(Modifier.PUBLIC) ? 2 : 1;
    }

    private CompileError error(Node n, String message) {
        return new CompileError(program.file, n.line, n.column, message);
    }
}
