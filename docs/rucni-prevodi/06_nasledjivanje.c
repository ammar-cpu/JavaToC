#include "darmar_rt.h"

typedef struct Nasledjivanje Nasledjivanje;
typedef struct Oblik Oblik;
typedef struct Pravougaonik Pravougaonik;
typedef struct Kvadrat Kvadrat;
typedef struct Krug Krug;
typedef struct A A;
typedef struct B B;
typedef struct C C;

typedef struct Oblik__vtable Oblik__vtable;
typedef struct Pravougaonik__vtable Pravougaonik__vtable;
typedef struct Kvadrat__vtable Kvadrat__vtable;
typedef struct Krug__vtable Krug__vtable;
typedef struct A__vtable A__vtable;
typedef struct B__vtable B__vtable;
typedef struct C__vtable C__vtable;

/* ---------- vtable struct-ovi ---------- */

struct Oblik__vtable {
    double (*povrsina)(Oblik* this);
    int32_t (*strane)(Oblik* this);
    void (*opisi)(Oblik* this);
};

struct Pravougaonik__vtable {
    Oblik__vtable super;
    double (*obim)(Pravougaonik* this);      /* prvi put deklarisana ovde */
};

struct Kvadrat__vtable {
    Pravougaonik__vtable super;
};

struct Krug__vtable {
    Oblik__vtable super;
};

struct A__vtable {
    int32_t (*ime)(A* this);                 /* tajna je private, otkrij niko ne redefinise */
};

struct B__vtable {
    A__vtable super;
};

struct C__vtable {
    B__vtable super;
};

/* ---------- struct-ovi klasa ---------- */

struct Nasledjivanje {
    char darmar_prazno;
};

struct Oblik {
    const Oblik__vtable* darmar_vt;
    int32_t id;
    Oblik* sledeci;
};

struct Pravougaonik {
    Oblik super;
    double a;
    double b;
};

struct Kvadrat {
    Pravougaonik super;
};

struct Krug {
    Oblik super;
    double r;
};

struct A {
    const A__vtable* darmar_vt;
    int32_t a;
};

struct B {
    A super;
    int32_t b;
};

struct C {
    B super;
    int32_t c;
};

/* ---------- prototipovi ---------- */

void Nasledjivanje__init(Nasledjivanje* this);
Nasledjivanje* Nasledjivanje__new(void);
void Nasledjivanje__main(void);
double Nasledjivanje__ukupno(Oblik* x, Oblik* y);

void Oblik__init(Oblik* this, int32_t id);
Oblik* Oblik__new(int32_t id);
double Oblik__povrsina(Oblik* this);
int32_t Oblik__strane(Oblik* this);
void Oblik__opisi(Oblik* this);

void Pravougaonik__init(Pravougaonik* this, int32_t id, double a, double b);
Pravougaonik* Pravougaonik__new(int32_t id, double a, double b);
double Pravougaonik__povrsina(Oblik* darmar_self);
int32_t Pravougaonik__strane(Oblik* darmar_self);
double Pravougaonik__obim(Pravougaonik* this);

void Kvadrat__init(Kvadrat* this, int32_t id, double a);
Kvadrat* Kvadrat__new(int32_t id, double a);
void Kvadrat__opisi(Oblik* darmar_self);
double Kvadrat__obim(Pravougaonik* darmar_self);

void Krug__init(Krug* this, int32_t id, double r);
Krug* Krug__new(int32_t id, double r);
double Krug__povrsina(Oblik* darmar_self);

void A__init(A* this);
A* A__new(void);
int32_t A__tajna(A* this);
int32_t A__otkrij(A* this);
int32_t A__ime(A* this);

void B__init(B* this);
B* B__new(void);
int32_t B__tajna(B* this);
int32_t B__ime(A* darmar_self);

void C__init(C* this);
C* C__new(void);

/* ---------- vtable-ovi: za svaki slot najizvedenija implementacija ---------- */

static const Oblik__vtable Oblik__vt = {
    .povrsina = Oblik__povrsina,
    .strane = Oblik__strane,
    .opisi = Oblik__opisi,
};

static const Pravougaonik__vtable Pravougaonik__vt = {
    .super = {
        .povrsina = Pravougaonik__povrsina,
        .strane = Pravougaonik__strane,
        .opisi = Oblik__opisi,
    },
    .obim = Pravougaonik__obim,
};

static const Kvadrat__vtable Kvadrat__vt = {
    .super = {
        .super = {
            .povrsina = Pravougaonik__povrsina,
            .strane = Pravougaonik__strane,
            .opisi = Kvadrat__opisi,
        },
        .obim = Kvadrat__obim,
    },
};

static const Krug__vtable Krug__vt = {
    .super = {
        .povrsina = Krug__povrsina,
        .strane = Oblik__strane,
        .opisi = Oblik__opisi,
    },
};

static const A__vtable A__vt = {
    .ime = A__ime,
};

static const B__vtable B__vt = {
    .super = {
        .ime = B__ime,
    },
};

static const C__vtable C__vt = {
    .super = {
        .super = {
            .ime = B__ime,
        },
    },
};

/* ---------- Nasledjivanje ---------- */

void Nasledjivanje__init(Nasledjivanje* this) {
}

Nasledjivanje* Nasledjivanje__new(void) {
    Nasledjivanje* this = darmar_new(sizeof(Nasledjivanje));
    Nasledjivanje__init(this);
    return this;
}

void Nasledjivanje__main(void) {
    double darmar_t1;
    double darmar_t2;
    double darmar_t3;
    int32_t darmar_t4;
    Oblik* darmar_t5;
    double darmar_t6;
    Oblik* darmar_t7;

    Oblik* o = (Oblik*)(Pravougaonik__new(1, (double)(2), (double)(3)));
    o->darmar_vt->opisi(o);
    darmar_print_int(o->darmar_vt->strane(o));
    darmar_println();

    Oblik* k = (Oblik*)(Kvadrat__new(2, (double)(5)));
    k->darmar_vt->opisi(k);
    darmar_print_int(k->darmar_vt->strane(k));
    darmar_println();

    Kvadrat* kv = Kvadrat__new(3, (double)(2));
    /* staticki tip je Kvadrat, a Kvadrat.opisi niko ne redefinise -> direktno */
    Kvadrat__opisi((Oblik*)kv);
    Pravougaonik* p = (Pravougaonik*)(kv);

    /* p.povrsina(): Pravougaonik.povrsina niko ne redefinise -> direktan poziv.
       Svi delovi se izracunaju pre ispisa (poziv bi mogao da ispise nesto). */
    darmar_t1 = Pravougaonik__povrsina((Oblik*)p);
    darmar_t2 = p->a;
    darmar_t3 = p->b;
    darmar_t4 = p->super.id;
    darmar_print_double(darmar_t1);
    darmar_print_str(" ");
    darmar_print_double(darmar_t2);
    darmar_print_str(" ");
    darmar_print_double(darmar_t3);
    darmar_print_str(" ");
    darmar_print_int(darmar_t4);
    darmar_println();

    /* slot obim je u Pravougaonik__vtable, a darmar_vt u Obliku */
    darmar_print_double(((const Pravougaonik__vtable*)((Oblik*)p)->darmar_vt)->obim(p));
    darmar_println();
    /* Kvadrat.obim niko ne redefinise -> direktno */
    darmar_print_double(Kvadrat__obim((Pravougaonik*)kv));
    darmar_println();
    Pravougaonik* pp = Pravougaonik__new(7, (double)(1), (double)(2));
    darmar_print_double(((const Pravougaonik__vtable*)((Oblik*)pp)->darmar_vt)->obim(pp));
    darmar_println();

    darmar_print_double(Nasledjivanje__ukupno(o, k));
    darmar_println();
    darmar_print_double(Nasledjivanje__ukupno((Oblik*)(kv), (Oblik*)(Krug__new(4, (double)(1)))));
    darmar_println();

    Oblik* isti = (Oblik*)(p);
    darmar_print_bool(isti == (Oblik*)(kv));
    darmar_println();
    darmar_print_bool(isti != o);
    darmar_println();

    o->sledeci = (Oblik*)(Krug__new(5, (double)(2)));
    o->sledeci->sledeci = (Oblik*)(kv);
    /* o.sledeci nije lokalna promenljiva: ide u privremenu, jer se koristi dva puta */
    darmar_t5 = o->sledeci;
    darmar_t6 = darmar_t5->darmar_vt->povrsina(darmar_t5);
    darmar_t7 = o->sledeci->sledeci;
    darmar_print_double(darmar_t6 + darmar_t7->darmar_vt->povrsina(darmar_t7));
    darmar_println();

    Oblik* prazan = Oblik__new(6);
    darmar_print_double(prazan->darmar_vt->povrsina(prazan));
    darmar_println();

    C* c = C__new();
    darmar_print_int(c->super.super.a);
    darmar_print_str(" ");
    darmar_print_int(c->super.b);
    darmar_print_str(" ");
    darmar_print_int(c->c);
    darmar_println();

    B* b = B__new();
    darmar_print_int(A__otkrij((A*)b));
    darmar_println();
    /* B.ime niko ne redefinise (C je ne menja) -> direktno */
    darmar_print_int(B__ime((A*)b));
    darmar_println();
    A* a = (A*)(b);
    darmar_print_int(a->darmar_vt->ime(a));
    darmar_println();
}

double Nasledjivanje__ukupno(Oblik* x, Oblik* y) {
    double darmar_t1;
    darmar_t1 = x->darmar_vt->povrsina(x);
    return darmar_t1 + y->darmar_vt->povrsina(y);
}

/* ---------- Oblik ---------- */

void Oblik__init(Oblik* this, int32_t id) {
    this->id = id;
    darmar_print_str("Oblik(");
    darmar_print_int(id);
    darmar_print_str(") ");
    this->darmar_vt->opisi(this);            /* virtuelno: kod deteta zove verziju deteta */
}

Oblik* Oblik__new(int32_t id) {
    Oblik* this = darmar_new(sizeof(Oblik));
    this->darmar_vt = &Oblik__vt;
    Oblik__init(this, id);
    return this;
}

double Oblik__povrsina(Oblik* this) {
    return (double)(0);
}

int32_t Oblik__strane(Oblik* this) {
    return 0;
}

void Oblik__opisi(Oblik* this) {
    int32_t darmar_t1;
    double darmar_t2;
    darmar_t1 = this->id;
    darmar_t2 = this->darmar_vt->povrsina(this);
    darmar_print_str("oblik ");
    darmar_print_int(darmar_t1);
    darmar_print_str(", povrsina ");
    darmar_print_double(darmar_t2);
    darmar_println();
}

/* ---------- Pravougaonik ---------- */

void Pravougaonik__init(Pravougaonik* this, int32_t id, double a, double b) {
    Oblik__init((Oblik*)this, id);
    this->b = (double)(1);
    this->a = a;
    this->b = b;
}

Pravougaonik* Pravougaonik__new(int32_t id, double a, double b) {
    Pravougaonik* this = darmar_new(sizeof(Pravougaonik));
    ((Oblik*)this)->darmar_vt = (const Oblik__vtable*)&Pravougaonik__vt;
    Pravougaonik__init(this, id, a, b);
    return this;
}

double Pravougaonik__povrsina(Oblik* darmar_self) {
    Pravougaonik* this = (Pravougaonik*)darmar_self;
    return this->a * this->b;
}

int32_t Pravougaonik__strane(Oblik* darmar_self) {
    Pravougaonik* this = (Pravougaonik*)darmar_self;
    return 4;
}

double Pravougaonik__obim(Pravougaonik* this) {
    return (double)(2) * (this->a + this->b);
}

/* ---------- Kvadrat ---------- */

void Kvadrat__init(Kvadrat* this, int32_t id, double a) {
    Pravougaonik__init((Pravougaonik*)this, id, a, a);
}

Kvadrat* Kvadrat__new(int32_t id, double a) {
    Kvadrat* this = darmar_new(sizeof(Kvadrat));
    ((Oblik*)this)->darmar_vt = (const Oblik__vtable*)&Kvadrat__vt;
    Kvadrat__init(this, id, a);
    return this;
}

void Kvadrat__opisi(Oblik* darmar_self) {
    Kvadrat* this = (Kvadrat*)darmar_self;
    darmar_print_str("kvadrat: ");
    Oblik__opisi((Oblik*)this);              /* super.opisi() */
}

double Kvadrat__obim(Pravougaonik* darmar_self) {
    Kvadrat* this = (Kvadrat*)darmar_self;
    return (double)(4) * this->super.a;
}

/* ---------- Krug ---------- */

void Krug__init(Krug* this, int32_t id, double r) {
    Oblik__init((Oblik*)this, id);
    this->r = r;
}

Krug* Krug__new(int32_t id, double r) {
    Krug* this = darmar_new(sizeof(Krug));
    ((Oblik*)this)->darmar_vt = (const Oblik__vtable*)&Krug__vt;
    Krug__init(this, id, r);
    return this;
}

double Krug__povrsina(Oblik* darmar_self) {
    Krug* this = (Krug*)darmar_self;
    double darmar_t1;
    darmar_t1 = (double)(3) * this->r * this->r;
    return darmar_t1 + Oblik__povrsina((Oblik*)this);    /* super.povrsina() */
}

/* ---------- A, B, C ---------- */

void A__init(A* this) {
    this->a = 1;
}

A* A__new(void) {
    A* this = darmar_new(sizeof(A));
    this->darmar_vt = &A__vt;
    A__init(this);
    return this;
}

int32_t A__tajna(A* this) {
    return 1;
}

int32_t A__otkrij(A* this) {
    return A__tajna(this);
}

int32_t A__ime(A* this) {
    return 10;
}

/* nema napisan konstruktor: podrazumevani zove super() */
void B__init(B* this) {
    A__init((A*)this);
    this->b = this->super.a + 1;
}

B* B__new(void) {
    B* this = darmar_new(sizeof(B));
    ((A*)this)->darmar_vt = (const A__vtable*)&B__vt;
    B__init(this);
    return this;
}

/* private: nije redefinisanje A.tajna, pa nema slot i prima B* */
int32_t B__tajna(B* this) {
    return 2;
}

int32_t B__ime(A* darmar_self) {
    B* this = (B*)darmar_self;
    return 20 + B__tajna(this);
}

void C__init(C* this) {
    B__init((B*)this);
    this->c = this->super.b * 10;
}

C* C__new(void) {
    C* this = darmar_new(sizeof(C));
    ((A*)this)->darmar_vt = (const A__vtable*)&C__vt;
    C__init(this);
    return this;
}

int main(void) {
    Nasledjivanje__main();
    return 0;
}