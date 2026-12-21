package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.ClassDecl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public final class ClassInfo {
    public final String name;
    public final ClassDecl decl;
    public final Type type = new Type(Type.Kind.CLASS, this);

    public ClassInfo parent;                                            // null za korensku klasu

    public final Map<String, FieldInfo> fields = new LinkedHashMap<>(); // redosled deklaracije
    public final List<MethodInfo> methods = new ArrayList<>();          // redosled deklaracije
    public final List<MethodInfo> constructors = new ArrayList<>();

    public ClassInfo(String name, ClassDecl decl) {
        this.name = name;
        this.decl = decl;
    }

    public boolean isSubclassOf(ClassInfo other) {
        for (ClassInfo c = this; c != null; c = c.parent)
            if (c == other) return true;
        return false;
    }

    public FieldInfo lookupField(String fieldName) {
        for (ClassInfo c = this; c != null; c = c.parent) {
            FieldInfo f = c.fields.get(fieldName);
            if (f != null) return f;
        }
        return null;
    }

    public List<MethodInfo> candidates(String methodName, int argCount, ClassInfo caller) {
        List<MethodInfo> result = new ArrayList<>();
        for (ClassInfo c = this; c != null; c = c.parent)
            for (MethodInfo m : c.methods)
                if (m.name.equals(methodName) && m.paramTypes.size() == argCount
                        && !m.isMain()
                        && (!m.isPrivate || m.owner == caller && m.owner == this)   // private se ne nasledjuje, kao u Javi
                        && result.stream().noneMatch(r -> r.sameParams(m)))
                    result.add(m);
        return result;
    }

    @Override public String toString() { return name; }
}
