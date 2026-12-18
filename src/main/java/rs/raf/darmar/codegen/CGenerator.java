package rs.raf.darmar.codegen;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.semantic.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class CGenerator implements AstVisitor<String> {

    // Rezervisane reci i imena iz C-a / runtime-a / zaglavlja koja ne smeju da se pojave
    // kao imena promenljivih u generisanom kodu
    private static final Set<String> C_RESERVED = Set.of(
            "auto", "break", "case", "char", "const", "continue", "default",
            "do", "double", "else", "enum", "extern", "float", "for", "goto",
            "if", "inline", "int", "long", "register", "restrict", "return",
            "short", "signed", "sizeof", "static", "struct", "switch",
            "typedef", "union", "unsigned", "void", "volatile", "while",
            "_Bool", "_Complex", "_Imaginary", "_Alignas", "_Alignof", "_Atomic",
            "_Generic", "_Noreturn", "_Static_assert", "_Thread_local",
            "main", "int32_t", "size_t", "NULL",
            // makroi iz stdint.h / stdlib.h koje generisani kod ukljucuje
            "INT32_MIN", "INT32_MAX", "SIZE_MAX", "EXIT_SUCCESS", "EXIT_FAILURE",
            "RAND_MAX", "MB_CUR_MAX"
    );

    private static final String INDENT = "    ";

    // Privremene promenljive tekuce funkcije (za redosled izracunavanja, vidi ordered)
    private List<String> temps;
    private int tempCounter;

    // Metode koje neka potklasa redefinise; poziv takve metode mora preko vtable-a
    private final Set<MethodInfo> overridden = new HashSet<>();
    // Metode koje imaju slot u vtable-u: prva deklaracija svake redefinisane metode
    private final Set<MethodInfo> slots = new HashSet<>();
    // Korenske klase hijerarhija koje imaju vtable (bar jedan slot negde u hijerarhiji)
    private final Set<ClassInfo> vtRoots = new HashSet<>();

    // Klasa ciji se clan upravo generise (za this, polja bez objekta i super)
    private ClassInfo currentClass;

    public String generate(Program program) {
        return program.accept(this);
    }

    // KONVERZIJA TIPOVA
    private String cType(Type t) {
        return switch (t.kind) {
            case INT -> "int32_t";
            case DOUBLE -> "double";
            case BOOLEAN -> "int";
            case STRING -> "const char*";
            case VOID -> "void";
            case CLASS -> className(t.cls) + "*";
            case NULL -> "void*";
        };
    }

    // Ime struct-a u C-u je ime klase (typedef struct Brojac Brojac;)
    private String className(ClassInfo c) {
        return cName(c.name);
    }

    // FUNKCIJA ZA ISPIS
    private String printFunction(Type t) {
        return switch (t.kind) {
            case INT -> "darmar_print_int";
            case DOUBLE -> "darmar_print_double";
            case BOOLEAN -> "darmar_print_bool";
            case STRING -> "darmar_print_str";
            default -> throw new UnsupportedOperationException(
                    "Nepodrzan tip za ispis: " + t.kind
            );
        };
    }

    // IME PROMENLJIVE U C-u
    // Ako se ime poklapa sa C kljucnom recju ili runtime prefiksom,
    // dodaje se '_' da generisani kod ne bi pukao pri kompajliranju.
    private String cName(String name) {
        if (C_RESERVED.contains(name) || name.startsWith("darmar_")) {
            return name + "_";
        }
        return name;
    }

    // IME METODE U C-u: Klasa__metoda
    // Sva imena funkcija idu kroz ovu metodu, pa je overloading (dodavanje tipova
    // parametara u ime) kasnije izmena na jednom mestu.
    private String methodName(MethodInfo m) {
        return className(m.owner) + "__" + m.name;
    }

    // IMPLICITNA KONVERZIJA
    // Semantika upisuje implicitTo kad se izraz pretvara u drugi tip
    // (int -> double, kasnije i potklasa -> nadklasa), generator samo dodaje kast.
    // Svaki izraz se generise preko ove metode, a ne direktno sa accept.
    // Konverzija u String (operand spajanja) se ne kastuje, ispis je radi sam.
    private String expr(Expr e) {
        String code = e.accept(this);
        if (e.implicitTo == null || e.implicitTo.kind == Type.Kind.STRING) {
            return code;
        }
        return "(" + cType(e.implicitTo) + ")(" + code + ")";
    }

    // Tip vrednosti posle implicitne konverzije
    private Type effectiveType(Expr e) {
        if (e.implicitTo == null || e.implicitTo.kind == Type.Kind.STRING) {
            return e.type;
        }
        return e.implicitTo;
    }

    // ---------------------------------------------------------------------
    // REDOSLED IZRACUNAVANJA
    // U C-u redosled operanada (a + b, argumenti f(a, b)) nije definisan, a u Javi je
    // sleva nadesno. Kad bi to moglo da promeni rezultat, raniji operand se izracuna u
    // privremenu promenljivu pomocu zarez-operatora, koji jeste tacka sekvenciranja:
    //     f() + g()   ->   (darmar_t1 = f(), darmar_t1 + g())
    // Privremene promenljive se deklarisu na pocetku funkcije.
    // ---------------------------------------------------------------------

    // Da li izraz moze da ima bocni efekat (poziv ili new)
    private boolean hasSideEffects(Expr e) {
        if (e instanceof MethodCall || e instanceof NewExpr) return true;
        if (e instanceof Binary b) return hasSideEffects(b.left) || hasSideEffects(b.right);
        if (e instanceof Unary u) return hasSideEffects(u.operand);
        if (e instanceof Cast c) return hasSideEffects(c.operand);
        if (e instanceof FieldAccess f) return hasSideEffects(f.target);
        return false;
    }

    // Da li vrednost izraza sigurno ne moze da promeni neki poziv izmedju.
    // Lokalne promenljive i parametri su sigurni jer Java nema reference na njih;
    // polja nisu, jer ih pozvana metoda moze promeniti.
    private boolean isStable(Expr e) {
        if (e instanceof IntLit || e instanceof DoubleLit || e instanceof BoolLit
                || e instanceof StringLit || e instanceof NullLit || e instanceof ThisExpr) {
            return true;
        }
        if (e instanceof Name n) return n.kind != Name.Kind.FIELD;
        if (e instanceof Unary u) return isStable(u.operand);
        if (e instanceof Cast c) return isStable(c.operand);
        if (e instanceof Binary b) return isStable(b.left) && isStable(b.right);
        return false;
    }

    private String newTemp(Type t) {
        if (temps == null) {
            throw new IllegalStateException("Privremena promenljiva van funkcije");
        }
        String name = "darmar_t" + (++tempCounter);
        temps.add(cType(t) + " " + name + ";");
        return name;
    }

    // Generise operande koji se u Javi izracunavaju redom. Operand ide u privremenu
    // promenljivu ako nije stabilan, a neki kasniji operand ima bocni efekat.
    // Dodele privremenim promenljivama se upisuju u prefix.
    private List<String> ordered(List<Expr> es, List<String> prefix) {
        return ordered(es, prefix, false);
    }

    // asArgs: operandi su argumenti poziva, pa im ne trebaju sopstvene spoljne zagrade
    private List<String> ordered(List<Expr> es, List<String> prefix, boolean asArgs) {
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < es.size(); i++) {
            Expr e = es.get(i);
            boolean laterEffect = false;
            for (int j = i + 1; j < es.size(); j++) {
                laterEffect |= hasSideEffects(es.get(j));
            }
            if (laterEffect && !isStable(e)) {
                String t = newTemp(effectiveType(e));
                prefix.add(t + " = " + expr(e));
                codes.add(t);
            } else {
                codes.add(asArgs ? unwrap(e) : expr(e));
            }
        }
        return codes;
    }

    // (p1, p2, code) ili samo code ako nema prefiksa
    private static String withPrefix(List<String> prefix, String code) {
        if (prefix.isEmpty()) return code;
        return "(" + String.join(", ", prefix) + ", " + code + ")";
    }

    // Telo funkcije sa sopstvenim privremenim promenljivama, deklarisanim na pocetku.
    // Koristice ga i konstruktori.
    private String functionBody(Supplier<String> body) {
        return functionBody("", body);
    }

    // prologue: naredba pre deklaracija privremenih (kast this kod redefinisanih metoda)
    private String functionBody(String prologue, Supplier<String> body) {
        List<String> savedTemps = temps;
        int savedCounter = tempCounter;
        temps = new ArrayList<>();
        tempCounter = 0;
        try {
            String code = body.get();                    // "{\n...}\n"
            if (temps.isEmpty() && prologue.isEmpty()) return code;
            StringBuilder decls = new StringBuilder();
            if (!prologue.isEmpty()) decls.append(INDENT).append(prologue).append("\n");
            for (String t : temps) decls.append(INDENT).append(t).append("\n");
            return "{\n" + decls + code.substring(2);
        } finally {
            temps = savedTemps;
            tempCounter = savedCounter;
        }
    }

    // ---------------------------------------------------------------------
    // POMOCNE ZA NAREDBE
    // ---------------------------------------------------------------------

    private static String indent(String code) {
        StringBuilder sb = new StringBuilder();
        for (String line : code.split("\n", -1)) {
            if (!line.isEmpty()) sb.append(INDENT).append(line);
            sb.append("\n");
        }
        sb.setLength(sb.length() - 1);                   // split dodaje jedan "\n" viska
        return sb.toString();
    }

    // Telo if/while/for uvek u viticastim zagradama (nema dvosmislenog else-a)
    private String body(Stmt s) {
        if (s instanceof Block) return s.accept(this);
        return "{\n" + indent(s.accept(this)) + "}\n";
    }

    // Naredba bez ";\n" na kraju, za zaglavlje for petlje
    private String bare(Stmt s) {
        if (s == null) return "";
        String code = s.accept(this);
        if (!code.endsWith(";\n")) {
            throw new IllegalStateException("Ocekivana prosta naredba u for: " + code);
        }
        return code.substring(0, code.length() - 2);
    }

    // Binary i Unary su uvek u zagradama; gde vec stoje unutar zagrada
    // (uslov, argument poziva) skida se jedan par, da ne bude if ((n > 10))
    private String unwrap(Expr e) {
        String code = expr(e);
        if ((e instanceof Binary || e instanceof Unary) && e.implicitTo == null
                && code.startsWith("(") && code.endsWith(")")) {
            String inner = code.substring(1, code.length() - 1);
            // (darmar_t1 = f(), ...) mora da zadrzi zagrade, inace bi zarez u
            // argumentu poziva postao separator argumenata
            if (!hasTopLevelComma(inner)) return inner;
        }
        return code;
    }

    private static boolean hasTopLevelComma(String code) {
        int depth = 0;
        boolean inString = false;
        for (int i = 0; i < code.length(); i++) {
            char ch = code.charAt(i);
            if (inString) {
                if (ch == '\\') i++;
                else if (ch == '"') inString = false;
            } else if (ch == '"') {
                inString = true;
            } else if (ch == '(') {
                depth++;
            } else if (ch == ')') {
                depth--;
            } else if (ch == ',' && depth == 0) {
                return true;
            }
        }
        return false;
    }

    private String cond(Expr e) {
        return unwrap(e);
    }

    // ---------------------------------------------------------------------
    // PROGRAM
    // ---------------------------------------------------------------------

    @Override
    public String visit(Program n) {
        StringBuilder sb = new StringBuilder();

        overridden.clear();
        slots.clear();
        vtRoots.clear();
        for (ClassDecl c : n.classes) {
            for (MethodInfo m : c.info.methods) {
                if (m.overrides != null) overridden.add(m.overrides);
            }
        }
        for (MethodInfo m : overridden) {
            MethodInfo slot = chainRoot(m);
            slots.add(slot);
            vtRoots.add(rootClass(slot.owner));
        }

        // Roditelj pre deteta: struct deteta sadrzi struct roditelja po vrednosti,
        // a u Javi dete sme da bude deklarisano pre roditelja
        List<ClassDecl> ordered = parentsFirst(n.classes);

        sb.append("#include \"darmar_rt.h\"\n\n");

        // typedef za sve klase, pa struct-ovi mogu da pokazuju jedni na druge
        for (ClassDecl c : n.classes) {
            String name = className(c.info);
            sb.append("typedef struct ").append(name).append(" ").append(name).append(";\n");
        }
        sb.append("\n");

        if (!vtRoots.isEmpty()) {
            for (ClassDecl c : n.classes) {
                if (!hasVtable(c.info)) continue;
                String vt = vtableType(c.info);
                sb.append("typedef struct ").append(vt).append(" ").append(vt).append(";\n");
            }
            sb.append("\n");
            for (ClassDecl c : ordered) {
                if (hasVtable(c.info)) sb.append(vtableStruct(c.info)).append("\n");
            }
        }

        for (ClassDecl c : ordered) {
            sb.append(structDecl(c)).append("\n");
        }

        // Prototipovi svih funkcija, pa redosled definicija nije bitan
        // (main poziva metodu ispod sebe, jedna klasa poziva drugu)
        for (ClassDecl c : n.classes) {
            for (ConstructorDecl k : constructorsOf(c)) {
                sb.append(initSignature(c, k)).append(";\n");
                sb.append(newSignature(c, k)).append(";\n");
            }
            for (MethodDecl m : c.methods) {
                sb.append(signature(m)).append(";\n");
            }
        }
        sb.append("\n");

        // vtable-ovi posle prototipova, jer pokazuju na funkcije
        for (ClassDecl c : n.classes) {
            if (hasVtable(c.info)) sb.append(vtableInstance(c.info)).append("\n");
        }

        for (ClassDecl c : n.classes) {
            sb.append(c.accept(this));
        }

        sb.append("int main(void) {\n");
        sb.append(INDENT).append(methodName(findMain(n).info)).append("();\n");
        sb.append(INDENT).append("return 0;\n");
        sb.append("}\n");

        return sb.toString();
    }

    // public static void main(String[] args)
    private static boolean isMain(MethodDecl m) {
        return m.name.equals("main") && m.isStatic()
                && m.returnType.name.equals("void")
                && m.params.size() == 1
                && m.params.get(0).type.name.equals("String[]");
    }

    private MethodDecl findMain(Program n) {
        for (ClassDecl c : n.classes) {
            for (MethodDecl m : c.methods) {
                if (isMain(m)) return m;
            }
        }
        throw new IllegalStateException("Program nema metodu main");
    }

    // ---------------------------------------------------------------------
    // KLASE
    // class Brojac { int vrednost; }  ->  struct Brojac { int32_t vrednost; };
    // Konstruktor se deli na Brojac__init (inicijalizatori polja, pa telo) i
    // Brojac__new (darmar_new + init). darmar_new je calloc, pa polja bez
    // inicijalizatora vec imaju 0 / 0.0 / false / NULL, kao u Javi.
    // ---------------------------------------------------------------------

    // struct Kvadrat { Pravougaonik super; ... };  roditelj je prvi clan, pa je
    // pokazivac na dete ujedno pokazivac na roditelja (C11 6.7.2.1p15).
    // Korenska klasa hijerarhije sa vtable-om ima darmar_vt kao prvi clan.
    private String structDecl(ClassDecl c) {
        ClassInfo ci = c.info;
        StringBuilder sb = new StringBuilder();
        sb.append("struct ").append(className(ci)).append(" {\n");
        if (ci.parent != null) {
            sb.append(INDENT).append(className(ci.parent)).append(" super;\n");
        } else if (hasVtable(ci)) {
            sb.append(INDENT).append("const ").append(vtableType(ci)).append("* darmar_vt;\n");
        } else if (c.fields.isEmpty()) {
            // prazan struct nije dozvoljen u standardnom C-u
            sb.append(INDENT).append("char darmar_prazno;\n");
        }
        for (FieldDecl f : c.fields) {
            sb.append(INDENT).append(cType(fieldType(f))).append(" ")
                    .append(cName(f.name)).append(";\n");
        }
        return sb.append("};\n").toString();
    }

    private static List<ClassDecl> parentsFirst(List<ClassDecl> classes) {
        Set<ClassDecl> out = new LinkedHashSet<>();
        for (ClassDecl c : classes) addParentsFirst(c.info, out);
        return new ArrayList<>(out);
    }

    private static void addParentsFirst(ClassInfo c, Set<ClassDecl> out) {
        if (out.contains(c.decl)) return;
        if (c.parent != null) addParentsFirst(c.parent, out);
        out.add(c.decl);
    }

    private static ClassInfo rootClass(ClassInfo c) {
        while (c.parent != null) c = c.parent;
        return c;
    }

    // Prva deklaracija metode u lancu redefinisanja (njen slot u vtable-u)
    private static MethodInfo chainRoot(MethodInfo m) {
        while (m.overrides != null) m = m.overrides;
        return m;
    }

    // "super.super." od klase from do pretka to: put do polja ili roditelja
    private static String superPath(ClassInfo from, ClassInfo to) {
        StringBuilder sb = new StringBuilder();
        for (ClassInfo c = from; c != to; c = c.parent) {
            if (c == null) throw new IllegalStateException(to + " nije predak klase " + from);
            sb.append("super.");
        }
        return sb.toString();
    }

    // Upcast pokazivaca: (Oblik*)p, ili samo p kad je vec tog tipa
    private String upcast(String code, ClassInfo from, ClassInfo to) {
        if (from == to) return code;
        return "(" + className(to) + "*)" + code;
    }

    // Isto, ali za levu stranu "->": ((Oblik*)p)->darmar_vt
    private String upcastForMember(String code, ClassInfo from, ClassInfo to) {
        if (from == to) return code;
        return "((" + className(to) + "*)" + code + ")";
    }

    // Polje f objekta obj ciji je staticki tip cls: p->super.id
    private String fieldRef(String obj, ClassInfo cls, FieldInfo f) {
        return obj + "->" + superPath(cls, f.owner) + cName(f.name);
    }

    // ---------------------------------------------------------------------
    // VTABLE
    // Slot dobijaju samo metode koje neka potklasa redefinise, u vtable-u klase
    // koja ih prva deklarise. vtable deteta pocinje vtable-om roditelja:
    //     struct Pravougaonik__vtable { Oblik__vtable super; double (*obim)(Pravougaonik* this); };
    // Sve implementacije slota primaju this tipa klase koja ga je deklarisala, pa se
    // u vtable upisuju bez kastovanja pokazivaca na funkciju.
    // ---------------------------------------------------------------------

    private boolean hasVtable(ClassInfo c) {
        return vtRoots.contains(rootClass(c));
    }

    private String vtableType(ClassInfo c) {
        return className(c) + "__vtable";
    }

    private String slotName(MethodInfo m) {
        return cName(m.name);
    }

    private List<MethodInfo> ownSlots(ClassInfo c) {
        List<MethodInfo> out = new ArrayList<>();
        for (MethodInfo m : c.methods) {
            if (slots.contains(m)) out.add(m);
        }
        return out;
    }

    private String vtableStruct(ClassInfo c) {
        StringBuilder sb = new StringBuilder();
        sb.append("struct ").append(vtableType(c)).append(" {\n");
        if (c.parent != null) {
            sb.append(INDENT).append(vtableType(c.parent)).append(" super;\n");
        }
        List<MethodInfo> own = ownSlots(c);
        if (c.parent == null && own.isEmpty()) {
            sb.append(INDENT).append("char darmar_prazno;\n");
        }
        for (MethodInfo m : own) {
            List<String> ps = new ArrayList<>();
            ps.add(className(c) + "* this");
            for (Type t : m.paramTypes) ps.add(cType(t));
            sb.append(INDENT).append(cType(m.returnType)).append(" (*").append(slotName(m))
                    .append(")(").append(String.join(", ", ps)).append(");\n");
        }
        return sb.append("};\n").toString();
    }

    // static const Kvadrat__vtable Kvadrat__vt = { .super = { ... }, ... };
    private String vtableInstance(ClassInfo c) {
        return "static const " + vtableType(c) + " " + className(c) + "__vt = "
                + vtableInit(c, c, "") + ";\n";
    }

    // Inicijalizator dela vtable-a koji odgovara klasi part, za objekte klase c
    private String vtableInit(ClassInfo part, ClassInfo c, String ind) {
        String in = ind + INDENT;
        StringBuilder sb = new StringBuilder("{\n");
        if (part.parent != null) {
            sb.append(in).append(".super = ").append(vtableInit(part.parent, c, in)).append(",\n");
        }
        List<MethodInfo> own = ownSlots(part);
        if (part.parent == null && own.isEmpty()) {
            sb.append(in).append(".darmar_prazno = 0,\n");
        }
        for (MethodInfo slot : own) {
            sb.append(in).append(".").append(slotName(slot)).append(" = ")
                    .append(methodName(implementation(c, slot))).append(",\n");
        }
        return sb.append(ind).append("}").toString();
    }

    // Najizvedenija implementacija slota vidljiva iz klase c
    private static MethodInfo implementation(ClassInfo c, MethodInfo slot) {
        for (ClassInfo k = c; k != null; k = k.parent) {
            for (MethodInfo m : k.methods) {
                if (m.isVirtual() && chainRoot(m) == slot) return m;
            }
        }
        throw new IllegalStateException("Nema implementacije za " + slot + " u " + c);
    }

    // Tip parametra this: kod redefinisane metode to je klasa koja ju je prva
    // deklarisala (isti potpis za ceo slot), inace sopstvena klasa
    private static ClassInfo selfClass(MethodInfo m) {
        return m.isVirtual() ? chainRoot(m).owner : m.owner;
    }

    private static Type fieldType(FieldDecl f) {
        return f.info != null ? f.info.type : f.type.resolved;
    }

    // Semantika dodaje podrazumevani konstruktor; ako ga nema (npr. AST napravljen
    // rucno), generator pravi isti: bez parametara, praznog tela.
    private static List<ConstructorDecl> constructorsOf(ClassDecl c) {
        if (!c.constructors.isEmpty()) {
            if (c.constructors.size() > 1) {
                // TODO: overloading konstruktora - tipovi parametara u ime (__init__int)
                throw new UnsupportedOperationException(
                        "TODO: vise konstruktora u klasi " + c.name);
            }
            return c.constructors;
        }
        return List.of(new ConstructorDecl(c.line, c.column, Set.of(), c.name, List.of(),
                null, new Block(c.line, c.column, List.of()), true));
    }

    private String params(List<Param> ps) {
        List<String> out = new ArrayList<>();
        for (Param p : ps) out.add(p.accept(this));
        return String.join(", ", out);
    }

    private String initSignature(ClassDecl c, ConstructorDecl k) {
        String self = className(c.info) + "* this";
        return "void " + className(c.info) + "__init(" + self
                + (k.params.isEmpty() ? "" : ", " + params(k.params)) + ")";
    }

    private String newSignature(ClassDecl c, ConstructorDecl k) {
        String name = className(c.info);
        return name + "* " + name + "__new(" + (k.params.isEmpty() ? "void" : params(k.params)) + ")";
    }

    // CLASS
    @Override
    public String visit(ClassDecl n) {
        StringBuilder sb = new StringBuilder();
        currentClass = n.info;

        for (ConstructorDecl k : constructorsOf(n)) {
            sb.append(constructor(n, k)).append("\n");
        }

        for (MethodDecl m : n.methods) {
            sb.append(m.accept(this));
            sb.append("\n");
        }

        return sb.toString();
    }

    // METHOD
    // Potpis: povratni tip, ime i parametri. main nema parametre u C-u (args se ne koristi).
    private String signature(MethodDecl m) {
        StringBuilder sb = new StringBuilder();
        sb.append(cType(m.info.returnType)).append(" ").append(methodName(m.info)).append("(");
        List<String> ps = new ArrayList<>();
        if (!m.info.isStatic) {
            // instance metoda dobija this; redefinisana prima tip klase slota
            ClassInfo self = selfClass(m.info);
            ps.add(className(self) + (self == m.info.owner ? "* this" : "* darmar_self"));
        }
        if (!isMain(m)) {
            for (Param p : m.params) ps.add(p.accept(this));
        }
        sb.append(ps.isEmpty() ? "void" : String.join(", ", ps));
        return sb.append(")").toString();
    }

    // Redefinisana metoda prvo kastuje darmar_self u sopstveni tip:
    //     Pravougaonik* this = (Pravougaonik*)darmar_self;
    @Override
    public String visit(MethodDecl n) {
        String prologue = "";
        if (!n.info.isStatic && selfClass(n.info) != n.info.owner) {
            String own = className(n.info.owner);
            prologue = own + "* this = (" + own + "*)darmar_self;";
        }
        String pro = prologue;
        return signature(n) + " " + functionBody(pro, () -> n.body.accept(this));
    }

    @Override
    public String visit(Param n) {
        Type t = n.info != null ? n.info.type : n.type.resolved;
        return cType(t) + " " + cName(n.name);
    }

    @Override
    public String visit(TypeNode n) {
        return cType(n.resolved);
    }

    // ---------------------------------------------------------------------
    // NAREDBE
    // ---------------------------------------------------------------------

    @Override
    public String visit(Block n) {
        StringBuilder sb = new StringBuilder();

        sb.append("{\n");
        for (Stmt stmt : n.stmts) {
            sb.append(indent(stmt.accept(this)));
        }
        sb.append("}\n");

        return sb.toString();
    }

    @Override
    public String visit(VarDeclStmt n) {
        StringBuilder sb = new StringBuilder();

        sb.append(cType(n.info.type));
        sb.append(" ");
        sb.append(cName(n.name));

        if (n.init != null) {
            sb.append(" = ");
            sb.append(unwrap(n.init));
        }

        sb.append(";\n");

        return sb.toString();
    }

    // Kad je cilj polje, a vrednost ima bocni efekat, Java prvo izracuna objekat,
    // a kod += i -= procita i staru vrednost polja, pa tek onda vrednost s desne strane:
    //     b.vrednost += b.pomeri();  ->  (darmar_t1 = b->vrednost,
    //                                     b->vrednost = darmar_t1 + Brojac__pomeri(b));
    // Sve je jedan izraz sa zarez-operatorom, pa radi i u zaglavlju for petlje.
    @Override
    public String visit(AssignStmt n) {
        boolean field = n.target instanceof FieldAccess
                || (n.target instanceof Name nm && nm.kind == Name.Kind.FIELD);
        if (!field || !hasSideEffects(n.value)) {
            return n.target.accept(this) + " " + n.op + " " + unwrap(n.value) + ";\n";
        }

        List<String> prefix = new ArrayList<>();
        String lhs;
        if (n.target instanceof FieldAccess fa) {
            String obj = expr(fa.target);
            if (!isStable(fa.target)) {
                String t = newTemp(effectiveType(fa.target));
                prefix.add(t + " = " + obj);
                obj = t;
            }
            lhs = fieldRef(obj, effectiveType(fa.target).cls, fa.field);
        } else {
            lhs = n.target.accept(this);
        }

        if (n.op.equals("=")) {
            prefix.add(lhs + " = " + unwrap(n.value));
        } else {
            String old = newTemp(n.target.type);
            prefix.add(old + " = " + lhs);
            String op = n.op.substring(0, 1);            // "+=" -> "+"
            prefix.add(lhs + " = " + old + " " + op + " " + expr(n.value));
        }
        return (prefix.size() == 1 ? prefix.get(0) : "(" + String.join(", ", prefix) + ")") + ";\n";
    }

    @Override
    public String visit(IncDecStmt n) {
        return n.target.accept(this)
                + n.op
                + ";\n";
    }

    // Izrazi ne nose ';' - dodaje ga iskaz
    @Override
    public String visit(ExprStmt n) {
        return n.expr.accept(this) + ";\n";
    }

    @Override
    public String visit(IfStmt n) {
        String code = "if (" + cond(n.cond) + ") " + body(n.thenStmt);
        if (n.elseStmt == null) {
            return code;
        }
        // "}\n" -> "} else ..."; else if ostaje u istom redu
        String elseCode = n.elseStmt instanceof IfStmt
                ? n.elseStmt.accept(this)
                : body(n.elseStmt);
        return code.substring(0, code.length() - 1) + " else " + elseCode;
    }

    @Override
    public String visit(WhileStmt n) {
        return "while (" + cond(n.cond) + ") " + body(n.body);
    }

    // Init i update su naredbe (deklaracija, dodela, ++, poziv), pa im se skida ";\n".
    // Bez uslova je beskonacna petlja, kao u Javi.
    @Override
    public String visit(ForStmt n) {
        return "for (" + bare(n.init) + "; "
                + (n.cond == null ? "" : cond(n.cond)) + "; "
                + bare(n.update) + ") "
                + body(n.body);
    }

    @Override
    public String visit(BreakStmt n) {
        return "break;\n";
    }

    @Override
    public String visit(ContinueStmt n) {
        return "continue;\n";
    }

    @Override
    public String visit(ReturnStmt n) {
        if (n.value == null) {
            return "return;\n";
        }
        return "return " + unwrap(n.value) + ";\n";
    }

    // ---------------------------------------------------------------------
    // IZRAZI
    // ---------------------------------------------------------------------

    // Integer.MIN_VALUE se ne pise kao -2147483648: to je u C-u unarni minus nad
    // 2147483648, koji ne staje u int, pa je ceo izraz tipa long i racun ide u 64 bita.
    @Override
    public String visit(IntLit n) {
        if (n.value == Integer.MIN_VALUE) {
            return "(-2147483647 - 1)";
        }
        return String.valueOf(n.value);
    }

    // Double.toString daje 2.5, 1.0E10, 4.9E-324 - sve su ispravni C literali
    @Override
    public String visit(DoubleLit n) {
        return Double.toString(n.value);
    }

    @Override
    public String visit(BoolLit n) {
        return n.value ? "1" : "0";
    }

    // '?' se escape-uje jer gcc sa -std=c11 ukljucuje trigrafe: "??!" bi postalo "|"
    @Override
    public String visit(StringLit n) {
        String s = n.value;

        s = s.replace("\\", "\\\\");
        s = s.replace("\"", "\\\"");
        s = s.replace("?", "\\?");
        s = s.replace("\n", "\\n");
        s = s.replace("\t", "\\t");
        s = s.replace("\r", "\\r");

        return "\"" + s + "\"";
    }

    @Override
    public String visit(Name n) {
        if (n.kind == Name.Kind.FIELD) {
            return fieldRef("this", currentClass, n.field);   // polje bez objekta unutar klase
        }
        return cName(n.name);
    }

    @Override
    public String visit(Binary n) {
        if (n.type != null && n.type.kind == Type.Kind.STRING) {
            throw new IllegalStateException(
                    "Spajanje sa String-om van ispisa, semantika je trebalo da ga odbije");
        }
        // && i || su vec sekvencirani u C-u (i kratko spajanje mora da ostane)
        if (n.op.equals("&&") || n.op.equals("||")) {
            return "(" + expr(n.left) + " " + n.op + " " + expr(n.right) + ")";
        }
        List<String> prefix = new ArrayList<>();
        List<String> ops = ordered(List.of(n.left, n.right), prefix);
        return withPrefix(prefix, "(" + ops.get(0) + " " + n.op + " " + ops.get(1) + ")");
    }

    // Operand ide u zagrade da "-" i "-5" ne bi postali "--5"
    @Override
    public String visit(Unary n) {
        return "(" + n.op + "(" + expr(n.operand) + "))";
    }

    @Override
    public String visit(Cast n) {
        return "(" + cType(n.target.resolved) + ")("
                + expr(n.operand) + ")";
    }

    @Override
    public String visit(NullLit n) {
        return "NULL";
    }

    // ---------------------------------------------------------------------
    // POZIVI I ISPIS
    // Vracaju izraz bez ';'.
    // ---------------------------------------------------------------------

    @Override
    public String visit(MethodCall n) {
        return switch (n.kind) {
            case PRINT -> print(n.args.get(0), false);
            case PRINTLN -> n.args.isEmpty() ? "darmar_println()" : print(n.args.get(0), true);
            // private instance metoda i super.m(): direktan poziv izabrane implementacije
            case DIRECT -> n.method.isStatic ? staticCall(n) : directCall(n);
            // niko je ne redefinise: direktan poziv je isto sto i virtuelni
            case VIRTUAL -> overridden.contains(n.method) ? virtualCall(n) : directCall(n);
        };
    }

    // Objekat poziva; bez objekta (i kod super.m()) to je this
    private Expr callTarget(MethodCall n) {
        if (n.target != null && !n.onSuper) return n.target;
        ThisExpr t = new ThisExpr(n.line, n.column);
        t.type = currentClass.type;
        return t;
    }

    // b.dohvati(x) -> Brojac__dohvati(b, x); dohvati(x) unutar klase -> Brojac__dohvati(this, x);
    // super.opisi() -> Oblik__opisi((Oblik*)this). Objekat se izracunava pre argumenata.
    private String directCall(MethodCall n) {
        Expr target = callTarget(n);
        List<Expr> operands = new ArrayList<>();
        operands.add(target);
        operands.addAll(n.args);
        List<String> prefix = new ArrayList<>();
        List<String> codes = ordered(operands, prefix, true);
        codes.set(0, upcast(codes.get(0), effectiveType(target).cls, selfClass(n.method)));
        return withPrefix(prefix, methodName(n.method) + "(" + String.join(", ", codes) + ")");
    }

    // o.povrsina() -> o->darmar_vt->povrsina(o)
    // p.obim()     -> ((const Pravougaonik__vtable*)((Oblik*)p)->darmar_vt)->obim(p)
    // Objekat se koristi dva puta, pa ide u privremenu promenljivu ako nije stabilan.
    private String virtualCall(MethodCall n) {
        Expr target = callTarget(n);
        ClassInfo cls = effectiveType(target).cls;
        MethodInfo slot = chainRoot(n.method);
        ClassInfo slotClass = slot.owner;
        ClassInfo root = rootClass(slotClass);

        List<String> prefix = new ArrayList<>();
        String obj;
        if (isStable(target)) {
            obj = unwrap(target);
        } else {
            obj = newTemp(effectiveType(target));
            prefix.add(obj + " = " + unwrap(target));
        }
        List<String> args = ordered(n.args, prefix, true);

        String vt = upcastForMember(obj, cls, root) + "->darmar_vt";
        if (slotClass != root) {
            vt = "((const " + vtableType(slotClass) + "*)" + vt + ")";
        }
        List<String> all = new ArrayList<>();
        all.add(upcast(obj, cls, slotClass));
        all.addAll(args);
        return withPrefix(prefix, vt + "->" + slotName(slot) + "(" + String.join(", ", all) + ")");
    }

    // f(a, b), Klasa.f(a, b), izraz.f(a, b) za staticku f.
    // Kod izraz.f() izraz se ipak izracunava zbog bocnih efekata (docs/ast.md).
    private String staticCall(MethodCall n) {
        List<String> prefix = new ArrayList<>();
        if (n.target != null && !(n.target instanceof Name t && t.kind == Name.Kind.CLASS)) {
            prefix.add("(void)(" + expr(n.target) + ")");
        }
        List<String> args = ordered(n.args, prefix, true);
        return withPrefix(prefix, methodName(n.method) + "(" + String.join(", ", args) + ")");
    }

    // Ispis jednog argumenta. Spajanje "a = " + a + ", b = " + b se razlaze na
    // niz poziva darmar_print_*, spojenih zarez-operatorom da ostane jedan izraz.
    // Java prvo izracuna ceo string pa ga ispise, pa ako neki deo ima bocni efekat
    // (npr. poziv koji i sam ispisuje), svi nestabilni delovi se prvo smeste u
    // privremene promenljive, a tek onda ispisuju.
    private String print(Expr arg, boolean newline) {
        List<Expr> parts = new ArrayList<>();
        flattenConcat(arg, parts);

        List<String> prefix = new ArrayList<>();
        List<String> codes;
        if (parts.size() > 1 && parts.stream().anyMatch(this::hasSideEffects)) {
            codes = new ArrayList<>();
            for (Expr p : parts) {
                if (isStable(p)) {
                    codes.add(unwrap(p));
                } else {
                    String t = newTemp(effectiveType(p));
                    prefix.add(t + " = " + expr(p));
                    codes.add(t);
                }
            }
        } else {
            codes = new ArrayList<>();
            for (Expr p : parts) codes.add(unwrap(p));
        }

        List<String> calls = new ArrayList<>(prefix);
        for (int i = 0; i < parts.size(); i++) {
            calls.add(printFunction(effectiveType(parts.get(i))) + "(" + codes.get(i) + ")");
        }
        if (newline) {
            calls.add("darmar_println()");
        }
        if (calls.size() == 1) {
            return calls.get(0);
        }
        return "(" + String.join(", ", calls) + ")";
    }

    // "x = " + 1 + 2 je ("x = " + 1) + 2, pa daje "x = 12";
    // 1 + 2 + "x" je (1 + 2) + "x": levi + je int i ostaje jedan deo, daje "3x".
    private static void flattenConcat(Expr e, List<Expr> out) {
        if (e instanceof Binary b && b.op.equals("+")
                && b.type != null && b.type.kind == Type.Kind.STRING) {
            flattenConcat(b.left, out);
            flattenConcat(b.right, out);
        } else {
            out.add(e);
        }
    }

    // ---------------------------------------------------------------------
    // KONSTRUKTORI I OBJEKTI
    // ---------------------------------------------------------------------

    // Brojac__init: super(...), pa inicijalizatori polja redom deklaracije, pa telo.
    // Brojac__new: alokacija, upis vtable-a, init, vraca pokazivac.
    private String constructor(ClassDecl c, ConstructorDecl k) {
        String init = initSignature(c, k) + " " + functionBody(() -> {
            StringBuilder sb = new StringBuilder("{\n");
            if (c.info.parent != null) {
                // super(...) pre inicijalizatora polja; ako ga nema, podrazumeva se super()
                SuperCtorCall sup = k.superCall != null
                        ? k.superCall : new SuperCtorCall(k.line, k.column, List.of());
                sb.append(indent(sup.accept(this)));
            }
            for (FieldDecl f : c.fields) {
                if (f.init != null) sb.append(indent(f.accept(this)));
            }
            for (Stmt st : k.body.stmts) {
                sb.append(indent(st.accept(this)));
            }
            return sb.append("}\n").toString();
        });

        String name = className(c.info);
        List<String> args = new ArrayList<>();
        args.add("this");
        for (Param p : k.params) args.add(cName(p.name));
        // vtable najizvedenije klase se upisuje pre __init, pa i konstruktor
        // roditelja koji pozove virtuelnu metodu dobija verziju deteta, kao u Javi
        String setVt = "";
        if (hasVtable(c.info)) {
            ClassInfo root = rootClass(c.info);
            setVt = root == c.info
                    ? INDENT + "this->darmar_vt = &" + name + "__vt;\n"
                    : INDENT + "((" + className(root) + "*)this)->darmar_vt = (const "
                    + vtableType(root) + "*)&" + name + "__vt;\n";
        }
        String alloc = newSignature(c, k) + " {\n"
                + INDENT + name + "* this = darmar_new(sizeof(" + name + "));\n"
                + setVt
                + INDENT + name + "__init(" + String.join(", ", args) + ");\n"
                + INDENT + "return this;\n"
                + "}\n";
        return init + "\n" + alloc;
    }

    // Inicijalizator polja, unutar Klasa__init
    @Override
    public String visit(FieldDecl n) {
        return "this->" + cName(n.name) + " = " + unwrap(n.init) + ";\n";
    }

    // Konstruktori se generisu preko constructor(ClassDecl, ConstructorDecl),
    // jer im treba klasa (polja, ime struct-a)
    @Override
    public String visit(ConstructorDecl n) {
        throw new IllegalStateException("Konstruktor se generise iz ClassDecl");
    }

    // super(id) -> Oblik__init((Oblik*)this, id)
    @Override
    public String visit(SuperCtorCall n) {
        ClassInfo parent = currentClass.parent;
        List<String> prefix = new ArrayList<>();
        List<String> args = new ArrayList<>();
        args.add(upcast("this", currentClass, parent));
        args.addAll(ordered(n.args, prefix, true));
        return withPrefix(prefix, className(parent) + "__init(" + String.join(", ", args) + ")")
                + ";\n";
    }

    @Override
    public String visit(ThisExpr n) {
        return "this";
    }

    // b.vrednost -> b->vrednost; polje pretka: p.id -> p->super.id
    @Override
    public String visit(FieldAccess n) {
        return fieldRef(expr(n.target), effectiveType(n.target).cls, n.field);
    }

    // new Brojac(10) -> Brojac__new(10)
    @Override
    public String visit(NewExpr n) {
        List<String> prefix = new ArrayList<>();
        List<String> args = ordered(n.args, prefix, true);
        return withPrefix(prefix, className(n.cls) + "__new(" + String.join(", ", args) + ")");
    }
}