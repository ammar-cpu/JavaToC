/* Rucni prevod tests/valid/07_preopterecenje.java.

   Pravila za preopterecivanje (dopuna pravila iz 05 i 06), ime pravi NameMangler:

   1. Ime funkcije je Klasa__metoda__<tipovi parametara>, jedno slovo po tipu:
          int -> i, double -> d, boolean -> b
      a klasa kao duzina imena + ime (da f(int, X) i f(iX) ne bi dali isto ime):
          Racun -> 5Racun, Pas -> 3Pas
      Primeri: uplati(int) -> Racun__uplati__i, Racun(int, double) -> Racun__init__id,
               opis(Zivotinja) -> Preopterecenje__opis__9Zivotinja.
   2. Bez parametara nema sufiksa: Brojac__dohvati, Tacka__init, Tacka__new.
      main ostaje Klasa__main (String[] args se ne prenosi u C).
   3. Konstruktor: Klasa__init__<tipovi> i Klasa__new__<tipovi>; super(...) zove
      __init izabranog konstruktora roditelja, a podrazumevani super() __init bez sufiksa.
   4. Slot u vtable-u nosi isti sufiks (zvuk i zvuk__i su dva slota), jer
      redefinisanje uvek ima iste tipove parametara.
   5. Koja se metoda poziva bira semantika (najspecificnija, po statickim tipovima
      argumenata); generator samo napise njeno ime. Zato opis(z) zove verziju
      za Zivotinju iako je z zapravo Pas.

   Povratni tip nije deo imena: Java ne dozvoljava preopterecivanje samo po njemu. */
#include "darmar_rt.h"

typedef struct Preopterecenje Preopterecenje;
typedef struct Racun Racun;
typedef struct Zivotinja Zivotinja;
typedef struct Pas Pas;
typedef struct Macka Macka;

typedef struct Zivotinja__vtable Zivotinja__vtable;
typedef struct Pas__vtable Pas__vtable;
typedef struct Macka__vtable Macka__vtable;

struct Zivotinja__vtable {
    void (*zvuk)(Zivotinja* this);
    void (*zvuk__i)(Zivotinja* this, int32_t);
};

struct Pas__vtable {
    Zivotinja__vtable super;                 /* zvuk(double) niko ne redefinise: nema slot */
};

struct Macka__vtable {
    Zivotinja__vtable super;
};

struct Preopterecenje {
    char darmar_prazno;
};

struct Racun {
    int32_t stanje;
    double kamata;
};

struct Zivotinja {
    const Zivotinja__vtable* darmar_vt;
    int32_t noge;
};

struct Pas {
    Zivotinja super;
    int32_t godine;
};

struct Macka {
    Zivotinja super;
};

void Preopterecenje__init(Preopterecenje* this);
Preopterecenje* Preopterecenje__new(void);
void Preopterecenje__main(void);
int32_t Preopterecenje__zbir__ii(int32_t a, int32_t b);
double Preopterecenje__zbir__dd(double a, double b);
int32_t Preopterecenje__zbir__iii(int32_t a, int32_t b, int32_t c);
void Preopterecenje__ispisi__i(int32_t x);
void Preopterecenje__ispisi__d(double x);
void Preopterecenje__ispisi__b(int x);
void Preopterecenje__ispisi__5Racun(Racun* x);
void Preopterecenje__opis__9Zivotinja(Zivotinja* z);
void Preopterecenje__opis__3Pas(Pas* p);

void Racun__init(Racun* this);
Racun* Racun__new(void);
void Racun__init__i(Racun* this, int32_t pocetno);
Racun* Racun__new__i(int32_t pocetno);
void Racun__init__id(Racun* this, int32_t pocetno, double kamata);
Racun* Racun__new__id(int32_t pocetno, double kamata);
void Racun__uplati__i(Racun* this, int32_t iznos);
void Racun__uplati__d(Racun* this, double iznos);
void Racun__uplati__ii(Racun* this, int32_t puta, int32_t iznos);

void Zivotinja__init(Zivotinja* this);
Zivotinja* Zivotinja__new(void);
void Zivotinja__init__i(Zivotinja* this, int32_t noge);
Zivotinja* Zivotinja__new__i(int32_t noge);
void Zivotinja__zvuk(Zivotinja* this);
void Zivotinja__zvuk__i(Zivotinja* this, int32_t puta);

void Pas__init__i(Pas* this, int32_t godine);
Pas* Pas__new__i(int32_t godine);
void Pas__zvuk(Zivotinja* darmar_self);
void Pas__zvuk__i(Zivotinja* darmar_self, int32_t puta);
void Pas__zvuk__d(Pas* this, double jacina);

void Macka__init(Macka* this);
Macka* Macka__new(void);
void Macka__zvuk(Zivotinja* darmar_self);

static const Zivotinja__vtable Zivotinja__vt = {
    .zvuk = Zivotinja__zvuk,
    .zvuk__i = Zivotinja__zvuk__i,
};

static const Pas__vtable Pas__vt = {
    .super = {
        .zvuk = Pas__zvuk,
        .zvuk__i = Pas__zvuk__i,
    },
};

static const Macka__vtable Macka__vt = {
    .super = {
        .zvuk = Macka__zvuk,
        .zvuk__i = Zivotinja__zvuk__i,
    },
};

/* ---------- Preopterecenje ---------- */

void Preopterecenje__init(Preopterecenje* this) {
}

Preopterecenje* Preopterecenje__new(void) {
    Preopterecenje* this = darmar_new(sizeof(Preopterecenje));
    Preopterecenje__init(this);
    return this;
}

void Preopterecenje__main(void) {
    Racun* r = Racun__new();
    Racun* r2 = Racun__new__i(100);
    Racun* r3 = Racun__new__id(50, 0.1);
    darmar_print_int(r->stanje);
    darmar_print_str(" ");
    darmar_print_int(r2->stanje);
    darmar_print_str(" ");
    darmar_print_int(r3->stanje);
    darmar_print_str(" ");
    darmar_print_double(r3->kamata);
    darmar_println();

    Racun__uplati__i(r, 10);
    Racun__uplati__d(r, 2.5);
    Racun__uplati__ii(r, 3, 4);
    darmar_print_int(r->stanje);
    darmar_println();

    darmar_print_int(Preopterecenje__zbir__ii(1, 2));
    darmar_println();
    darmar_print_double(Preopterecenje__zbir__dd(1.5, (double)(2)));
    darmar_println();
    darmar_print_int(Preopterecenje__zbir__iii(1, 2, 3));
    darmar_println();

    Preopterecenje__ispisi__i(5);
    Preopterecenje__ispisi__d(5.0);
    Preopterecenje__ispisi__b(1);
    Preopterecenje__ispisi__5Racun(r2);
    Preopterecenje__ispisi__5Racun(NULL);

    Pas* p = Pas__new__i(3);
    Zivotinja* z = (Zivotinja*)(p);
    Preopterecenje__opis__3Pas(p);
    Preopterecenje__opis__9Zivotinja(z);         /* staticki tip z je Zivotinja */

    z->darmar_vt->zvuk(z);
    z->darmar_vt->zvuk__i(z, 2);
    Zivotinja* m = (Zivotinja*)(Macka__new());
    m->darmar_vt->zvuk(m);
    m->darmar_vt->zvuk__i(m, 3);

    /* Pas.zvuk(int) i Pas.zvuk(double) niko ne redefinise -> direktno */
    Pas__zvuk__i((Zivotinja*)p, 2);
    Pas__zvuk__d(p, 1.5);
    darmar_print_int(z->noge);
    darmar_print_str(" ");
    darmar_print_int(m->noge);
    darmar_print_str(" ");
    darmar_print_int(p->godine);
    darmar_println();
}

int32_t Preopterecenje__zbir__ii(int32_t a, int32_t b) {
    return a + b;
}

double Preopterecenje__zbir__dd(double a, double b) {
    return a + b + 0.5;
}

int32_t Preopterecenje__zbir__iii(int32_t a, int32_t b, int32_t c) {
    return a + b + c;
}

void Preopterecenje__ispisi__i(int32_t x) {
    darmar_print_str("int ");
    darmar_print_int(x);
    darmar_println();
}

void Preopterecenje__ispisi__d(double x) {
    darmar_print_str("double ");
    darmar_print_double(x);
    darmar_println();
}

void Preopterecenje__ispisi__b(int x) {
    darmar_print_str("boolean ");
    darmar_print_bool(x);
    darmar_println();
}

void Preopterecenje__ispisi__5Racun(Racun* x) {
    darmar_print_str("racun ");
    darmar_print_bool(x == NULL);
    darmar_println();
}

void Preopterecenje__opis__9Zivotinja(Zivotinja* z) {
    darmar_print_str("zivotinja sa ");
    darmar_print_int(z->noge);
    darmar_print_str(" noge");
    darmar_println();
}

void Preopterecenje__opis__3Pas(Pas* p) {
    darmar_print_str("pas star ");
    darmar_print_int(p->godine);
    darmar_println();
}

/* ---------- Racun ---------- */

void Racun__init(Racun* this) {
    this->stanje = 1;
}

Racun* Racun__new(void) {
    Racun* this = darmar_new(sizeof(Racun));
    Racun__init(this);
    return this;
}

void Racun__init__i(Racun* this, int32_t pocetno) {
    this->stanje = pocetno;
}

Racun* Racun__new__i(int32_t pocetno) {
    Racun* this = darmar_new(sizeof(Racun));
    Racun__init__i(this, pocetno);
    return this;
}

void Racun__init__id(Racun* this, int32_t pocetno, double kamata) {
    this->stanje = pocetno;
    this->kamata = kamata;
}

Racun* Racun__new__id(int32_t pocetno, double kamata) {
    Racun* this = darmar_new(sizeof(Racun));
    Racun__init__id(this, pocetno, kamata);
    return this;
}

void Racun__uplati__i(Racun* this, int32_t iznos) {
    this->stanje += iznos;
}

void Racun__uplati__d(Racun* this, double iznos) {
    this->stanje += (int32_t)(iznos * (double)(10));
}

void Racun__uplati__ii(Racun* this, int32_t puta, int32_t iznos) {
    for (int32_t i = 0; i < puta; i++) {
        Racun__uplati__i(this, iznos);
    }
}

/* ---------- Zivotinja, Pas, Macka ---------- */

void Zivotinja__init(Zivotinja* this) {
    this->noge = 2;
}

Zivotinja* Zivotinja__new(void) {
    Zivotinja* this = darmar_new(sizeof(Zivotinja));
    this->darmar_vt = &Zivotinja__vt;
    Zivotinja__init(this);
    return this;
}

void Zivotinja__init__i(Zivotinja* this, int32_t noge) {
    this->noge = noge;
}

Zivotinja* Zivotinja__new__i(int32_t noge) {
    Zivotinja* this = darmar_new(sizeof(Zivotinja));
    this->darmar_vt = &Zivotinja__vt;
    Zivotinja__init__i(this, noge);
    return this;
}

void Zivotinja__zvuk(Zivotinja* this) {
    darmar_print_str("...");
    darmar_println();
}

void Zivotinja__zvuk__i(Zivotinja* this, int32_t puta) {
    for (int32_t i = 0; i < puta; i++) {
        this->darmar_vt->zvuk(this);         /* virtuelno: kod Macke "mjau" */
    }
}

void Pas__init__i(Pas* this, int32_t godine) {
    Zivotinja__init__i((Zivotinja*)this, 4);  /* super(4) */
    this->godine = godine;
}

Pas* Pas__new__i(int32_t godine) {
    Pas* this = darmar_new(sizeof(Pas));
    ((Zivotinja*)this)->darmar_vt = (const Zivotinja__vtable*)&Pas__vt;
    Pas__init__i(this, godine);
    return this;
}

void Pas__zvuk(Zivotinja* darmar_self) {
    Pas* this = (Pas*)darmar_self;
    darmar_print_str("av");
    darmar_println();
}

void Pas__zvuk__i(Zivotinja* darmar_self, int32_t puta) {
    Pas* this = (Pas*)darmar_self;
    darmar_print_int(puta);
    darmar_print_str("x ");
    Zivotinja__zvuk__i((Zivotinja*)this, puta);   /* super.zvuk(puta) */
}

void Pas__zvuk__d(Pas* this, double jacina) {
    darmar_print_str("AV ");
    darmar_print_double(jacina);
    darmar_println();
}

/* nema konstruktor: podrazumevani zove super() bez parametara */
void Macka__init(Macka* this) {
    Zivotinja__init((Zivotinja*)this);
}

Macka* Macka__new(void) {
    Macka* this = darmar_new(sizeof(Macka));
    ((Zivotinja*)this)->darmar_vt = (const Zivotinja__vtable*)&Macka__vt;
    Macka__init(this);
    return this;
}

void Macka__zvuk(Zivotinja* darmar_self) {
    Macka* this = (Macka*)darmar_self;
    darmar_print_str("mjau");
    darmar_println();
}

int main(void) {
    Preopterecenje__main();
    return 0;
}