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
 */
public final class NameMangler {

    // Rezervisane reci i imena iz C-a / runtime-a / zaglavlja koja ne smeju da se pojave
    // kao imena promenljivih, polja i struct-ova u generisanom kodu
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

    private NameMangler() {
    }

    // Ime promenljive, parametra ili polja. Ako se poklapa sa C kljucnom recju ili
    // runtime prefiksom, dodaje se '_' da generisani kod ne bi pukao pri kompajliranju.
    public static String ident(String name) {
        if (C_RESERVED.contains(name) || name.startsWith("darmar_")) {
            return name + "_";
        }
        return name;
    }

    // Ime struct-a je ime klase (typedef struct Brojac Brojac;)
    public static String className(ClassInfo c) {
        return ident(c.name);
    }

    // Klasa__metoda__<tipovi>
    public static String method(MethodInfo m) {
        return className(m.owner) + "__" + m.name + suffix(m.paramTypes);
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
            case CLASS -> t.cls.name.length() + t.cls.name;
            default -> throw new IllegalArgumentException("Tip ne moze biti parametar: " + t);
        };
    }
}