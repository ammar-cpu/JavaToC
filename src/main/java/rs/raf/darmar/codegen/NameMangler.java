package rs.raf.darmar.codegen;

import rs.raf.darmar.semantic.ClassInfo;
import rs.raf.darmar.semantic.MethodInfo;
import rs.raf.darmar.semantic.Type;

import java.util.List;
import java.util.Set;

/**
 * Sva imena koja generisani C kod dobija od Java imena.
 *
 * Funkcije: Klasa__metoda__<tipovi parametara>, da preopterecene metode i konstruktori
 * dobiju razlicita imena. Svaki tip je jedno slovo, a klasa duzina imena + ime:
 *     uplati(int)            -> Racun__uplati__i
 *     Racun(int, double)     -> Racun__init__id, Racun__new__id
 *     opis(Zivotinja)        -> Klasa__opis__9Zivotinja
 * Duzina je tu da f(int, X) i f(iX) ne bi dali isto ime. Bez parametara nema
 * sufiksa (Brojac__dohvati, Tacka__init). Povratni tip nije deo imena, jer Java ne
 * dozvoljava preopterecivanje samo po njemu.
 *
 * '_' u Java imenu postaje "_1" (kao u JNI-ju), pa "__" u C imenu uvek dolazi od
 * prevodioca: metoda b__c klase A i metoda c klase A__b ne daju isto ime, a
 * korisnicko ime ne moze da pocne sa darmar_ ni da se zavrsi sa '_'.
 */
public final class NameMangler {

    // C kljucne reci koje nisu i kljucne reci Jave, i imena iz zaglavlja bez '_'
    // (ostala imena iz stdint.h i stddef.h imaju '_', pa ih escape vec pokriva)
    private static final Set<String> C_RESERVED = Set.of(
            "auto", "extern", "inline", "register", "restrict", "signed", "sizeof",
            "struct", "typedef", "union", "unsigned",
            "main", "NULL", "offsetof"
    );

    // Imena koja prevodilac dodaje posle Klasa__ (konstruktor, alokacija, vtable),
    // pa metoda sa tim imenom dobija '_' na kraju: init() -> Tacka__init_
    private static final Set<String> GENERATED = Set.of("init", "vt", "vtable");

    private NameMangler() {
    }

    // Ime promenljive, parametra ili polja: '_' -> "_1", a C kljucna rec dobija '_'
    // na kraju, sto escape-ovano ime inace nikad nema
    public static String ident(String name) {
        String s = name.replace("_", "_1");
        return C_RESERVED.contains(s) ? s + "_" : s;
    }

    // Ime struct-a je ime klase (struct Brojac), a i prefiks svih njenih funkcija
    public static String className(ClassInfo c) {
        return ident(c.name);
    }

    // Klasa__metoda__<tipovi>; posle Klasa__ C kljucne reci ne smetaju, pa samo escape '_'
    public static String method(MethodInfo m) {
        String name = m.name.replace("_", "_1");
        if (GENERATED.contains(name)) name += "_";
        return className(m.owner) + "__" + name + suffix(m.paramTypes);
    }

    // Klasa__init__<tipovi>: inicijalizacija objekta (super, polja, telo konstruktora)
    public static String init(ClassInfo c, List<Type> params) {
        return className(c) + "__init" + suffix(params);
    }

    // Klasa__new__<tipovi>: alokacija + init
    public static String alloc(ClassInfo c, List<Type> params) {
        return className(c) + "__new" + suffix(params);
    }

    // Ime slota u vtable-u: metoda__<tipovi>. Redefinisanje uvek ima iste tipove
    // parametara, pa sve implementacije padaju u isti slot.
    public static String slot(MethodInfo m) {
        return ident(m.name) + suffix(m.paramTypes);
    }

    // "" bez parametara, inace "__" + kod svakog tipa
    public static String suffix(List<Type> params) {
        if (params.isEmpty()) return "";
        StringBuilder sb = new StringBuilder("__");
        for (Type t : params) sb.append(typeCode(t));
        return sb.toString();
    }

    private static String typeCode(Type t) {
        return switch (t.kind) {
            case INT -> "i";
            case DOUBLE -> "d";
            case BOOLEAN -> "b";
            case CLASS -> className(t.cls).length() + className(t.cls);
            default -> throw new IllegalArgumentException("Tip ne moze biti parametar: " + t);
        };
    }
}