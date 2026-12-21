package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.error.CompileError;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Treci prolaz: opsezi, tipovi izraza i izbor metoda. */
public class TypeChecker implements AstVisitor<Type> {
    private final Program program;
    private final Map<String, ClassInfo> classes;

    private ClassInfo currentClass;
    private MethodInfo currentMethod;    // null u inicijalizatoru polja
    private FieldDecl currentField;      // null van inicijalizatora polja
    private String noThis;               // razlog zasto nema this, inace null
    private int loops;                   // broj petlji oko tekuce naredbe
    private final Deque<Map<String, VarInfo>> scopes = new ArrayDeque<>();

    public TypeChecker(Program program, Map<String, ClassInfo> classes) {
        this.program = program;
        this.classes = classes;
    }

    public void check() { program.accept(this); }

    private CompileError error(Node n, String message) {
        return new CompileError(program.file, n.line, n.column, message);
    }

    // OPSEZI

    private VarInfo declare(Node decl, String name, Type type, boolean isParam) {
        if (lookupVar(name) != null) throw error(decl, "promenljiva " + name + " vec postoji");
        VarInfo v = new VarInfo(name, type, isParam, decl);
        scopes.peek().put(name, v);
        return v;
    }

    private VarInfo lookupVar(String name) {
        for (Map<String, VarInfo> s : scopes)
            if (s.containsKey(name)) return s.get(name);
        return null;
    }

    // TIPOVI

    private Type expr(Expr e) {
        e.type = e.accept(this);
        return e.type;
    }

    // izraz se dodeljuje promenljivoj, parametru ili povratnoj vrednosti
    private void convert(Expr e, Type target) {
        if (!e.type.isAssignableTo(target)) throw error(e, "tip " + e.type + " ne moze da se pretvori u " + target);
        if (e.type != target && e.type != Type.NULL) e.implicitTo = target;
    }

    private void condition(Expr e) {
        if (expr(e) != Type.BOOLEAN) throw error(e, "uslov mora biti boolean, a ne " + e.type);
    }

    private static boolean printable(Type t) {
        return t.isNumeric() || t == Type.BOOLEAN || t == Type.STRING;
    }

    // private clan se vidi samo iz svoje klase i samo preko tog tipa, jer se ne nasledjuje
    private FieldInfo field(Node n, ClassInfo cls, String name) {
        FieldInfo f = cls.lookupField(name);
        if (f != null && f.isPrivate && (f.owner != currentClass || f.owner != cls))
            throw error(n, "polje " + f + " je private");
        return f;
    }

    // DEKLARACIJE

    @Override public Type visit(Program n) {
        for (ClassDecl c : n.classes) c.accept(this);
        return null;
    }

    @Override public Type visit(ClassDecl n) {
        currentClass = n.info;
        for (FieldDecl f : n.fields) f.accept(this);
        for (ConstructorDecl k : n.constructors) k.accept(this);
        for (MethodDecl m : n.methods) m.accept(this);
        return null;
    }

    @Override public Type visit(FieldDecl n) {
        if (n.init == null) return null;
        currentField = n;
        expr(n.init);
        convert(n.init, n.info.type);
        currentField = null;
        return null;
    }

    @Override public Type visit(ConstructorDecl n) {
        currentMethod = n.info;
        scopes.push(new HashMap<>());
        for (Param p : n.params) p.accept(this);
        checkSuperCall(n);
        n.body.accept(this);
        scopes.pop();
        new FlowChecker(program.file).check(n.body);
        currentMethod = null;
        return null;
    }

    private void checkSuperCall(ConstructorDecl n) {
        ClassInfo parent = currentClass.parent;
        if (n.superCall == null) {
            if (parent == null) return;
            n.superCall = new SuperCtorCall(n.line, n.column, List.of());
        }
        SuperCtorCall s = n.superCall;
        noThis = "u argumentima super(...)";             // objekat jos nije napravljen
        for (Expr a : s.args) expr(a);
        noThis = null;
        if (parent != null) s.ctor = pickConstructor(s, parent, s.args);
        else if (!s.args.isEmpty()) throw error(s, "klasa " + currentClass + " nema roditelja");
    }

    @Override public Type visit(MethodDecl n) {
        currentMethod = n.info;
        noThis = n.isStatic() ? "u static metodi" : null;
        scopes.push(new HashMap<>());
        for (Param p : n.params) p.accept(this);
        n.body.accept(this);
        scopes.pop();
        new FlowChecker(program.file).check(n.body);
        if (n.info.returnType != Type.VOID && !returns(n.body))
            throw error(n, "metoda " + n.info + " mora da se zavrsi sa return");
        noThis = null;
        currentMethod = null;
        return null;
    }

    // pojednostavljeno pravilo iz jezik.md
    private static boolean returns(Stmt s) {
        if (s instanceof ReturnStmt) return true;
        if (s instanceof Block b) return !b.stmts.isEmpty() && returns(b.stmts.get(b.stmts.size() - 1));
        return s instanceof IfStmt i && i.elseStmt != null && returns(i.thenStmt) && returns(i.elseStmt);
    }

    @Override public Type visit(Param n) {
        // args iz main nema tip u jeziku, STRING sluzi da ga visit(Name) odbije
        Type t = n.type.resolved != null ? n.type.resolved : Type.STRING;
        n.info = declare(n, n.name, t, true);
        return null;
    }

    @Override public Type visit(TypeNode n) {
        return ClassCollector.resolve(n, classes, program.file);
    }

    // NAREDBE

    @Override public Type visit(Block n) {
        scopes.push(new HashMap<>());
        for (Stmt s : n.stmts) s.accept(this);
        scopes.pop();
        return null;
    }

    @Override public Type visit(VarDeclStmt n) {
        // pre inicijalizatora, jer se u "int x = x;" kao u Javi misli na novo x
        n.info = declare(n, n.name, n.type.accept(this), false);
        if (n.init != null) {
            expr(n.init);
            convert(n.init, n.info.type);
        }
        return null;
    }

    @Override public Type visit(AssignStmt n) {
        Type target = expr(n.target);
        Type value = expr(n.value);
        if (n.op.equals("=")) {
            convert(n.value, target);
            return null;
        }
        if (!target.isNumeric() || !value.isNumeric())
            throw error(n, n.op + " ne radi nad " + target + " i " + value);
        // int += double je ispravno, Java sama kastuje rezultat u int
        if (target == Type.DOUBLE) convert(n.value, target);
        return null;
    }

    @Override public Type visit(IncDecStmt n) {
        if (!expr(n.target).isNumeric()) throw error(n, n.op + " ne radi nad " + n.target.type);
        return null;
    }

    @Override public Type visit(IfStmt n) {
        condition(n.cond);
        n.thenStmt.accept(this);
        if (n.elseStmt != null) n.elseStmt.accept(this);
        return null;
    }

    @Override public Type visit(WhileStmt n) {
        condition(n.cond);
        loops++;
        n.body.accept(this);
        loops--;
        return null;
    }

    @Override public Type visit(ForStmt n) {
        scopes.push(new HashMap<>());
        if (n.init != null) n.init.accept(this);
        if (n.cond != null) condition(n.cond);
        if (n.update != null) n.update.accept(this);
        loops++;
        n.body.accept(this);
        loops--;
        scopes.pop();
        return null;
    }

    @Override public Type visit(BreakStmt n) {
        if (loops == 0) throw error(n, "break van petlje");
        return null;
    }

    @Override public Type visit(ContinueStmt n) {
        if (loops == 0) throw error(n, "continue van petlje");
        return null;
    }

    @Override public Type visit(ReturnStmt n) {
        Type t = currentMethod.returnType;
        if (n.value == null) {
            if (t != Type.VOID) throw error(n, "return mora da vrati " + t);
            return null;
        }
        if (t == Type.VOID) throw error(n, "ovde return ne sme da vrati vrednost");
        expr(n.value);
        convert(n.value, t);
        return null;
    }

    @Override public Type visit(ExprStmt n) {
        expr(n.expr);
        return null;
    }

    // ispravan super(...) je AstBuilder vec izdvojio iz tela
    @Override public Type visit(SuperCtorCall n) {
        throw error(n, "super(...) mora biti prva naredba konstruktora");
    }

    // IZRAZI

    @Override public Type visit(IntLit n)    { return Type.INT; }
    @Override public Type visit(DoubleLit n) { return Type.DOUBLE; }
    @Override public Type visit(BoolLit n)   { return Type.BOOLEAN; }
    @Override public Type visit(NullLit n)   { return Type.NULL; }

    // string u ispisu obradjuje printArg
    @Override public Type visit(StringLit n) { throw error(n, "String je dozvoljen samo u ispisu"); }

    @Override public Type visit(ThisExpr n) {
        if (noThis != null) throw error(n, "this ne postoji " + noThis);
        return currentClass.type;
    }

    @Override public Type visit(Name n) {
        n.var = lookupVar(n.name);
        if (n.var != null) {
            if (n.var.type == Type.STRING) throw error(n, n.name + " iz main ne moze da se koristi");
            n.kind = n.var.isParam ? Name.Kind.PARAM : Name.Kind.LOCAL;
            return n.var.type;
        }
        n.field = field(n, currentClass, n.name);
        if (n.field == null) throw error(n, "nepoznato ime " + n.name);
        if (noThis != null) throw error(n, "polje " + n.name + " ne moze da se koristi " + noThis);
        // Java odbija polje koje se cita pre svoje deklaracije
        if (currentField != null && n.field.owner == currentClass) {
            List<FieldDecl> fields = currentClass.decl.fields;
            if (fields.indexOf(n.field.decl) >= fields.indexOf(currentField))
                throw error(n, "polje " + n.name + " se koristi pre deklaracije");
        }
        n.kind = Name.Kind.FIELD;
        return n.field.type;
    }

    @Override public Type visit(FieldAccess n) {
        Type t = expr(n.target);
        if (t.kind != Type.Kind.CLASS) throw error(n, "tip " + t + " nema polja");
        n.field = field(n, t.cls, n.name);
        if (n.field == null) throw error(n, "klasa " + t + " nema polje " + n.name);
        return n.field.type;
    }

    @Override public Type visit(Unary n) {
        Type t = expr(n.operand);
        if (n.op.equals("!") ? t != Type.BOOLEAN : !t.isNumeric())
            throw error(n, n.op + " ne radi nad " + t);
        return t;
    }

    @Override public Type visit(Cast n) {
        Type target = n.target.accept(this);
        if (!expr(n.operand).isNumeric()) throw error(n, "kast iz " + n.operand.type + " u " + target + " nije dozvoljen");
        return target;
    }

    @Override public Type visit(Binary n) {
        expr(n.left);
        expr(n.right);
        return binary(n);
    }

    // tipovi operanada su vec upisani
    private Type binary(Binary n) {
        Type l = n.left.type, r = n.right.type;
        boolean numeric = l.isNumeric() && r.isNumeric();
        boolean ok = switch (n.op) {
            case "&&", "||" -> l == Type.BOOLEAN && r == Type.BOOLEAN;
            case "==", "!=" -> numeric || l == Type.BOOLEAN && r == Type.BOOLEAN || comparable(l, r);
            case "%" -> l == Type.INT && r == Type.INT;
            default -> numeric;
        };
        if (!ok) throw error(n, n.op + " ne radi nad " + l + " i " + r);

        // zajednicki tip operanada: double ili nadklasa
        Type common = l.isAssignableTo(r) ? r : l;
        convert(n.left, common);
        convert(n.right, common);
        return switch (n.op) {
            case "+", "-", "*", "/", "%" -> common;
            default -> Type.BOOLEAN;
        };
    }

    private static boolean comparable(Type l, Type r) {
        return l.isReference() && r.isReference() && (l.isAssignableTo(r) || r.isAssignableTo(l));
    }

    @Override public Type visit(NewExpr n) {
        n.cls = classes.get(n.className);
        if (n.cls == null) throw error(n, "nepoznata klasa " + n.className);
        for (Expr a : n.args) expr(a);
        n.ctor = pickConstructor(n, n.cls, n.args);
        return n.cls.type;
    }

    // POZIVI

    @Override public Type visit(MethodCall n) {
        if (isSystemOut(n.target)) return print(n);

        ClassInfo cls = currentClass;
        if (n.onSuper) {
            if (noThis != null) throw error(n, "super ne postoji " + noThis);
            cls = currentClass.parent;
            if (cls == null) throw error(n, "klasa " + currentClass + " nema roditelja");
        } else if (n.target != null && !isClassName(n.target)) {
            Type t = expr(n.target);
            if (t.kind != Type.Kind.CLASS) throw error(n, "tip " + t + " nema metode");
            cls = t.cls;
        } else if (n.target instanceof Name c) {
            c.kind = Name.Kind.CLASS;
            c.cls = cls = classes.get(c.name);
        }

        for (Expr a : n.args) expr(a);
        n.method = pick(n, cls.candidates(n.name, n.args.size(), currentClass), n.args,
                "klasa " + cls + " nema dostupnu metodu " + n.name);
        if (!n.method.isStatic) {
            if (n.target instanceof Name c && c.kind == Name.Kind.CLASS)
                throw error(n, "metoda " + n.method + " nije static");
            if (n.target == null && noThis != null)
                throw error(n, "metoda " + n.method + " ne moze da se pozove " + noThis);
        }
        n.kind = n.onSuper || !n.method.isVirtual() ? MethodCall.Kind.DIRECT : MethodCall.Kind.VIRTUAL;
        return n.method.returnType;
    }

    // promenljiva ili polje istog imena imaju prednost, kao u Javi
    private boolean isClassName(Expr e) {
        return e instanceof Name n && !n.inParens && isFree(n.name) && classes.containsKey(n.name);
    }

    private boolean isSystemOut(Expr e) {
        return e instanceof FieldAccess f && f.name.equals("out")
                && f.target instanceof Name n && n.name.equals("System") && !n.inParens && isFree("System");
    }

    private boolean isFree(String name) {
        return lookupVar(name) == null && currentClass.lookupField(name) == null;
    }

    private MethodInfo pickConstructor(Node n, ClassInfo cls, List<Expr> args) {
        List<MethodInfo> candidates = new ArrayList<>();
        for (MethodInfo k : cls.constructors)
            if (k.paramTypes.size() == args.size() && (!k.isPrivate || cls == currentClass)) candidates.add(k);
        return pick(n, candidates, args, "klasa " + cls + " nema dostupan konstruktor " + cls);
    }

    // najspecificnija metoda kojoj odgovaraju argumenti, pravila su u jezik.md
    private MethodInfo pick(Node n, List<MethodInfo> candidates, List<Expr> args, String missing) {
        List<Type> types = args.stream().map(a -> a.type).toList();
        List<MethodInfo> fit = candidates.stream().filter(m -> assignable(types, m.paramTypes)).toList();
        String call = "(" + types.stream().map(Type::toString).collect(Collectors.joining(", ")) + ")";
        if (fit.isEmpty()) throw error(n, missing + call);

        for (MethodInfo m : fit) {
            if (!fit.stream().allMatch(o -> assignable(m.paramTypes, o.paramTypes))) continue;
            for (int i = 0; i < args.size(); i++) convert(args.get(i), m.paramTypes.get(i));
            return m;
        }
        throw error(n, "dvosmislen poziv " + fit.get(0).name + call);
    }

    private static boolean assignable(List<Type> from, List<Type> to) {
        for (int i = 0; i < from.size(); i++)
            if (!from.get(i).isAssignableTo(to.get(i))) return false;
        return true;
    }

    // ISPIS

    private Type print(MethodCall n) {
        boolean ln = n.name.equals("println");
        if (!ln && !n.name.equals("print")) throw error(n, "System.out ima samo print i println");
        if (n.args.size() > 1 || n.args.isEmpty() && !ln) throw error(n, n.name + " prima jedan argument");
        for (Expr a : n.args) printArg(a);
        n.kind = ln ? MethodCall.Kind.PRINTLN : MethodCall.Kind.PRINT;
        return Type.VOID;
    }

    // jedino mesto gde sme String, zato ne ide kroz expr
    private void printArg(Expr e) {
        if (e instanceof StringLit) {
            e.type = Type.STRING;
        } else if (e instanceof Binary b && b.op.equals("+")) {
            printArg(b.left);
            printArg(b.right);
            boolean concat = b.left.type == Type.STRING || b.right.type == Type.STRING;
            b.type = concat ? Type.STRING : binary(b);
        } else {
            expr(e);
        }
        if (!printable(e.type)) throw error(e, "tip " + e.type + " ne moze da se ispise");
    }
}
