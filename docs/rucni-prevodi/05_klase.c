/* Rucni prevod tests/valid/05_klase.java.
   Klasa -> struct, referenca -> pokazivac, instance metoda dobija this kao prvi parametar.
   Konstruktor se deli na Klasa__init (inicijalizatori polja, pa telo) i
   Klasa__new (alokacija + init). darmar_new je calloc, pa polja bez
   inicijalizatora vec imaju 0 / 0.0 / false / NULL, kao u Javi.
   Redosled: typedef-ovi, struct-ovi, prototipovi, funkcije, main. */
#include "darmar_rt.h"

typedef struct Klase Klase;
typedef struct Brojac Brojac;
typedef struct Tacka Tacka;
typedef struct Racun Racun;
typedef struct Cvor Cvor;

/* Klasa bez polja: prazan struct nije dozvoljen u standardnom C-u */
struct Klase {
    char darmar_prazno;
};

struct Brojac {
    int32_t vrednost;
};

struct Tacka {
    double x;
    double y;
    int postavljena;
    Tacka* sledeca;
};

struct Racun {
    int32_t stanje;
    int32_t brojUplata;
    double kamata;
    double duplaKamata;
};

struct Cvor {
    int32_t vrednost;
    Cvor* sledeci;
};

void Klase__init(Klase* this);
Klase* Klase__new(void);
void Klase__main(void);
Brojac* Klase__napravi(int32_t v);
int32_t Klase__procitaj(Brojac* b);

void Brojac__init(Brojac* this, int32_t pocetna);
Brojac* Brojac__new(int32_t pocetna);
void Brojac__postavi(Brojac* this, int32_t v);
int32_t Brojac__dohvati(Brojac* this);
void Brojac__uvecaj(Brojac* this);
void Brojac__uvecajZa(Brojac* this, int32_t n);
int32_t Brojac__pomeri(Brojac* this);
int Brojac__isti(Brojac* this, Brojac* drugi);

void Tacka__init(Tacka* this);
Tacka* Tacka__new(void);

void Racun__init(Racun* this, int32_t pocetno);
Racun* Racun__new(int32_t pocetno);
void Racun__uplati(Racun* this, int32_t iznos);
int32_t Racun__stanje(Racun* this);
double Racun__saKamatom(Racun* this);
int Racun__bogatiji(Racun* this, Racun* drugi);

void Cvor__init(Cvor* this, int32_t vrednost, Cvor* sledeci);
Cvor* Cvor__new(int32_t vrednost, Cvor* sledeci);
int32_t Cvor__zbir(Cvor* this);
int32_t Cvor__duzina(Cvor* this);

/* ---------- Klase ---------- */

void Klase__init(Klase* this) {
}

Klase* Klase__new(void) {
    Klase* this = darmar_new(sizeof(Klase));
    Klase__init(this);
    return this;
}

void Klase__main(void) {
    int32_t darmar_t1;
    int32_t darmar_t2;
    Brojac* b = Brojac__new(10);
    darmar_print_int(Brojac__dohvati(b));
    darmar_println();
    Brojac__uvecaj(b);
    Brojac__uvecaj(b);
    darmar_print_int(Brojac__dohvati(b));
    darmar_println();

    b->vrednost = 100;
    b->vrednost += 5;
    b->vrednost++;
    darmar_print_int(b->vrednost);
    darmar_println();

    Brojac* isti = b;
    Brojac__uvecajZa(isti, 4);
    darmar_print_int(Brojac__dohvati(b));
    darmar_println();
    darmar_print_bool(isti == b);
    darmar_println();
    darmar_print_bool(Brojac__isti(b, isti));
    darmar_println();
    darmar_print_bool(Brojac__new(1) != b);
    darmar_println();
    darmar_print_int(Brojac__dohvati(Brojac__new(3)));
    darmar_println();

    /* b.vrednost += b.pomeri(): Java procita staru vrednost polja pre poziva,
       a u C-u je redosled kod b->vrednost += ... nedefinisan */
    b->vrednost = 10;
    darmar_t1 = b->vrednost;
    b->vrednost = darmar_t1 + Brojac__pomeri(b);
    darmar_print_int(b->vrednost);
    darmar_println();

    Tacka* t = Tacka__new();
    darmar_print_double(t->x);
    darmar_println();
    darmar_print_bool(t->postavljena);
    darmar_println();
    darmar_print_bool(t->sledeca == NULL);
    darmar_println();
    t->x = 1.5;
    t->y = t->x * (double)(2);
    t->sledeca = Tacka__new();
    t->sledeca->x = (double)(7);
    darmar_print_str("t = (");
    darmar_print_double(t->x);
    darmar_print_str(", ");
    darmar_print_double(t->y);
    darmar_print_str("), sledeca.x = ");
    darmar_print_double(t->sledeca->x);
    darmar_println();

    Racun* r = Racun__new(25);
    Racun__uplati(r, 10);
    Racun__uplati(r, 15);
    darmar_print_int(Racun__stanje(r));
    darmar_println();
    darmar_print_int(r->brojUplata);
    darmar_println();
    darmar_print_double(Racun__saKamatom(r));
    darmar_println();
    darmar_print_bool(Racun__bogatiji(r, Racun__new(0)));
    darmar_println();

    Cvor* lista = Cvor__new(1, Cvor__new(2, Cvor__new(3, NULL)));
    darmar_print_int(Cvor__zbir(lista));
    darmar_println();
    darmar_print_int(Cvor__duzina(lista));
    darmar_println();
    darmar_print_int(lista->sledeci->sledeci->vrednost);
    darmar_println();
    lista->sledeci->vrednost = 20;
    darmar_print_int(Cvor__zbir(lista));
    darmar_println();

    darmar_print_int(Klase__procitaj(Klase__napravi(7)));
    darmar_println();
    /* oba napravi(...) moraju da ispisu pre sabiranja, levi prvi */
    darmar_t2 = Brojac__dohvati(Klase__napravi(1));
    darmar_print_int(darmar_t2 + Brojac__dohvati(Klase__napravi(2)));
    darmar_println();
    Brojac* nema = NULL;
    darmar_print_bool(nema == NULL);
    darmar_println();
}

Brojac* Klase__napravi(int32_t v) {
    darmar_print_str("[napravi ");
    darmar_print_int(v);
    darmar_print_str("] ");
    return Brojac__new(v);
}

int32_t Klase__procitaj(Brojac* b) {
    return Brojac__dohvati(b);
}

/* ---------- Brojac ---------- */

void Brojac__init(Brojac* this, int32_t pocetna) {
    Brojac__postavi(this, pocetna);
}

Brojac* Brojac__new(int32_t pocetna) {
    Brojac* this = darmar_new(sizeof(Brojac));
    Brojac__init(this, pocetna);
    return this;
}

void Brojac__postavi(Brojac* this, int32_t v) {
    this->vrednost = v;
}

int32_t Brojac__dohvati(Brojac* this) {
    return this->vrednost;
}

void Brojac__uvecaj(Brojac* this) {
    this->vrednost++;
}

void Brojac__uvecajZa(Brojac* this, int32_t n) {
    for (int32_t i = 0; i < n; i++) {
        Brojac__uvecaj(this);
    }
}

int32_t Brojac__pomeri(Brojac* this) {
    this->vrednost += 1000;
    return 1;
}

int Brojac__isti(Brojac* this, Brojac* drugi) {
    return this == drugi;
}

/* ---------- Tacka ---------- */

/* nema konstruktor ni inicijalizatore: podrazumevani konstruktor ne radi nista */
void Tacka__init(Tacka* this) {
}

Tacka* Tacka__new(void) {
    Tacka* this = darmar_new(sizeof(Tacka));
    Tacka__init(this);
    return this;
}

/* ---------- Racun ---------- */

/* inicijalizatori polja redom deklaracije, pa telo konstruktora */
void Racun__init(Racun* this, int32_t pocetno) {
    this->stanje = 50;
    this->kamata = 0.5;
    this->duplaKamata = this->kamata * (double)(2);
    darmar_print_str("pre konstruktora: ");
    darmar_print_int(this->stanje);
    darmar_print_str(", ");
    darmar_print_double(this->duplaKamata);
    darmar_println();
    this->stanje += pocetno;
}

Racun* Racun__new(int32_t pocetno) {
    Racun* this = darmar_new(sizeof(Racun));
    Racun__init(this, pocetno);
    return this;
}

void Racun__uplati(Racun* this, int32_t iznos) {
    this->stanje += iznos;
    this->brojUplata++;
}

/* metoda sa istim imenom kao polje: u C-u nema sukoba (Racun__stanje i this->stanje) */
int32_t Racun__stanje(Racun* this) {
    return this->stanje;
}

double Racun__saKamatom(Racun* this) {
    return (double)(this->stanje) + (double)(this->stanje) * this->kamata;
}

int Racun__bogatiji(Racun* this, Racun* drugi) {
    return this->stanje > drugi->stanje;
}

/* ---------- Cvor ---------- */

void Cvor__init(Cvor* this, int32_t vrednost, Cvor* sledeci) {
    this->vrednost = vrednost;
    this->sledeci = sledeci;
}

Cvor* Cvor__new(int32_t vrednost, Cvor* sledeci) {
    Cvor* this = darmar_new(sizeof(Cvor));
    Cvor__init(this, vrednost, sledeci);
    return this;
}

int32_t Cvor__zbir(Cvor* this) {
    int32_t s = 0;
    Cvor* c = this;
    while (c != NULL) {
        s += c->vrednost;
        c = c->sledeci;
    }
    return s;
}

int32_t Cvor__duzina(Cvor* this) {
    if (this->sledeci == NULL) {
        return 1;
    }
    return 1 + Cvor__duzina(this->sledeci);
}

int main(void) {
    Klase__main();
    return 0;
}