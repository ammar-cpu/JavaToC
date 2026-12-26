#include "darmar_rt.h"

struct Kalkulator;
struct Izraz;
struct Broj;
struct Binarni;
struct Zbir;
struct Razlika;
struct Proizvod;
struct Kolicnik;
struct Stepen;
struct Element;
struct Stek;
struct Brojac;

typedef struct Izraz__vtable Izraz__vtable;
typedef struct Broj__vtable Broj__vtable;
typedef struct Binarni__vtable Binarni__vtable;
typedef struct Zbir__vtable Zbir__vtable;
typedef struct Razlika__vtable Razlika__vtable;
typedef struct Proizvod__vtable Proizvod__vtable;
typedef struct Kolicnik__vtable Kolicnik__vtable;
typedef struct Stepen__vtable Stepen__vtable;

struct Izraz__vtable {
    double (*vrednost)(struct Izraz* this);
    int32_t (*dubina)(struct Izraz* this);
    int32_t (*cvorova)(struct Izraz* this);
    void (*ispisi)(struct Izraz* this);
};

struct Broj__vtable {
    Izraz__vtable super;
};

struct Binarni__vtable {
    Izraz__vtable super;
    void (*znak)(struct Binarni* this);
};

struct Zbir__vtable {
    Binarni__vtable super;
};

struct Razlika__vtable {
    Binarni__vtable super;
};

struct Proizvod__vtable {
    Binarni__vtable super;
};

struct Kolicnik__vtable {
    Binarni__vtable super;
};

struct Stepen__vtable {
    Binarni__vtable super;
};

struct Kalkulator {
    char darmar_prazno;
};

struct Izraz {
    const Izraz__vtable* darmar_vt;
};

struct Broj {
    struct Izraz super;
    double v;
    int ceo;
};

struct Binarni {
    struct Izraz super;
    struct Izraz* levi;
    struct Izraz* desni;
};

struct Zbir {
    struct Binarni super;
};

struct Razlika {
    struct Binarni super;
};

struct Proizvod {
    struct Binarni super;
};

struct Kolicnik {
    struct Binarni super;
};

struct Stepen {
    struct Binarni super;
};

struct Element {
    double vrednost;
    struct Element* ispod;
};

struct Stek {
    struct Element* vrh;
    int32_t velicina;
    int32_t greske;
};

struct Brojac {
    int32_t zbir;
    int32_t koraka;
};

void Kalkulator__init(struct Kalkulator* this);
struct Kalkulator* Kalkulator__new(void);
void Kalkulator__main(void);
int32_t Kalkulator__faktorijel__i(int32_t n);
int32_t Kalkulator__stepen__ii(int32_t osnova, int32_t n);
double Kalkulator__stepen__di(double osnova, int32_t n);
int32_t Kalkulator__abs__i(int32_t x);
double Kalkulator__abs__d(double x);
double Kalkulator__koren__d(double x);
int32_t Kalkulator__nzd__ii(int32_t a, int32_t b);
int Kalkulator__jeProst__i(int32_t n);
void Izraz__init(struct Izraz* this);
struct Izraz* Izraz__new(void);
double Izraz__vrednost(struct Izraz* this);
int32_t Izraz__dubina(struct Izraz* this);
int32_t Izraz__cvorova(struct Izraz* this);
void Izraz__ispisi(struct Izraz* this);
void Broj__init__i(struct Broj* this, int32_t v);
struct Broj* Broj__new__i(int32_t v);
void Broj__init__d(struct Broj* this, double v);
struct Broj* Broj__new__d(double v);
double Broj__vrednost(struct Izraz* darmar_self);
void Broj__ispisi(struct Izraz* darmar_self);
void Binarni__init__5Izraz5Izraz(struct Binarni* this, struct Izraz* levi, struct Izraz* desni);
struct Binarni* Binarni__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni);
int32_t Binarni__dubina(struct Izraz* darmar_self);
int32_t Binarni__cvorova(struct Izraz* darmar_self);
void Binarni__znak(struct Binarni* this);
void Binarni__ispisi(struct Izraz* darmar_self);
void Zbir__init__5Izraz5Izraz(struct Zbir* this, struct Izraz* levi, struct Izraz* desni);
struct Zbir* Zbir__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni);
double Zbir__vrednost(struct Izraz* darmar_self);
void Zbir__znak(struct Binarni* darmar_self);
void Razlika__init__5Izraz5Izraz(struct Razlika* this, struct Izraz* levi, struct Izraz* desni);
struct Razlika* Razlika__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni);
double Razlika__vrednost(struct Izraz* darmar_self);
void Razlika__znak(struct Binarni* darmar_self);
void Proizvod__init__5Izraz5Izraz(struct Proizvod* this, struct Izraz* levi, struct Izraz* desni);
struct Proizvod* Proizvod__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni);
double Proizvod__vrednost(struct Izraz* darmar_self);
void Proizvod__znak(struct Binarni* darmar_self);
void Kolicnik__init__5Izraz5Izraz(struct Kolicnik* this, struct Izraz* levi, struct Izraz* desni);
struct Kolicnik* Kolicnik__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni);
double Kolicnik__vrednost(struct Izraz* darmar_self);
void Kolicnik__znak(struct Binarni* darmar_self);
void Stepen__init__5Izraz5Izraz(struct Stepen* this, struct Izraz* osnova, struct Izraz* izlozilac);
struct Stepen* Stepen__new__5Izraz5Izraz(struct Izraz* osnova, struct Izraz* izlozilac);
double Stepen__vrednost(struct Izraz* darmar_self);
void Stepen__znak(struct Binarni* darmar_self);
int32_t Stepen__dubina(struct Izraz* darmar_self);
void Element__init__d7Element(struct Element* this, double vrednost, struct Element* ispod);
struct Element* Element__new__d7Element(double vrednost, struct Element* ispod);
void Stek__init(struct Stek* this);
struct Stek* Stek__new(void);
void Stek__stavi__d(struct Stek* this, double x);
void Stek__stavi__i(struct Stek* this, int32_t x);
double Stek__skini(struct Stek* this);
double Stek__vrh(struct Stek* this);
int32_t Stek__velicina(struct Stek* this);
void Stek__primeni__i(struct Stek* this, int32_t op);
void Brojac__init(struct Brojac* this);
struct Brojac* Brojac__new(void);
int32_t Brojac__sledeci(struct Brojac* this);

static const Izraz__vtable Izraz__vt = {
    .vrednost = Izraz__vrednost,
    .dubina = Izraz__dubina,
    .cvorova = Izraz__cvorova,
    .ispisi = Izraz__ispisi,
};

static const Broj__vtable Broj__vt = {
    .super = {
        .vrednost = Broj__vrednost,
        .dubina = Izraz__dubina,
        .cvorova = Izraz__cvorova,
        .ispisi = Broj__ispisi,
    },
};

static const Binarni__vtable Binarni__vt = {
    .super = {
        .vrednost = Izraz__vrednost,
        .dubina = Binarni__dubina,
        .cvorova = Binarni__cvorova,
        .ispisi = Binarni__ispisi,
    },
    .znak = Binarni__znak,
};

static const Zbir__vtable Zbir__vt = {
    .super = {
        .super = {
            .vrednost = Zbir__vrednost,
            .dubina = Binarni__dubina,
            .cvorova = Binarni__cvorova,
            .ispisi = Binarni__ispisi,
        },
        .znak = Zbir__znak,
    },
};

static const Razlika__vtable Razlika__vt = {
    .super = {
        .super = {
            .vrednost = Razlika__vrednost,
            .dubina = Binarni__dubina,
            .cvorova = Binarni__cvorova,
            .ispisi = Binarni__ispisi,
        },
        .znak = Razlika__znak,
    },
};

static const Proizvod__vtable Proizvod__vt = {
    .super = {
        .super = {
            .vrednost = Proizvod__vrednost,
            .dubina = Binarni__dubina,
            .cvorova = Binarni__cvorova,
            .ispisi = Binarni__ispisi,
        },
        .znak = Proizvod__znak,
    },
};

static const Kolicnik__vtable Kolicnik__vt = {
    .super = {
        .super = {
            .vrednost = Kolicnik__vrednost,
            .dubina = Binarni__dubina,
            .cvorova = Binarni__cvorova,
            .ispisi = Binarni__ispisi,
        },
        .znak = Kolicnik__znak,
    },
};

static const Stepen__vtable Stepen__vt = {
    .super = {
        .super = {
            .vrednost = Stepen__vrednost,
            .dubina = Stepen__dubina,
            .cvorova = Binarni__cvorova,
            .ispisi = Binarni__ispisi,
        },
        .znak = Stepen__znak,
    },
};

void Kalkulator__init(struct Kalkulator* this) {
}

struct Kalkulator* Kalkulator__new(void) {
    struct Kalkulator* this = darmar_new(sizeof(struct Kalkulator));
    Kalkulator__init(this);
    return this;
}

void Kalkulator__main(void) {
    struct Izraz* darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    struct Izraz* darmar_t4;
    double darmar_t5;
    int32_t darmar_t6;
    int32_t darmar_t7;
    struct Izraz* darmar_t8;
    double darmar_t9;
    struct Izraz* darmar_t10;
    double darmar_t11;
    double darmar_t12;
    int32_t darmar_t13;
    int32_t darmar_t14;
    int32_t darmar_t15;
    double darmar_t16;
    double darmar_t17;
    double darmar_t18;
    int32_t darmar_t19;
    double darmar_t20;
    int32_t darmar_t21;
    int32_t darmar_t22;
    int32_t darmar_t23;
    int32_t darmar_t24;
    int32_t darmar_t25;
    struct Izraz* e = (struct Izraz*)((darmar_t1 = (struct Izraz*)((darmar_t2 = (struct Izraz*)((darmar_t3 = (struct Izraz*)(Broj__new__i(3)), Zbir__new__5Izraz5Izraz(darmar_t3, (struct Izraz*)(Broj__new__d(4.5))))), Proizvod__new__5Izraz5Izraz(darmar_t2, (struct Izraz*)((darmar_t4 = (struct Izraz*)(Broj__new__i(10)), Razlika__new__5Izraz5Izraz(darmar_t4, (struct Izraz*)(Broj__new__i(2)))))))), Kolicnik__new__5Izraz5Izraz(darmar_t1, (struct Izraz*)(Broj__new__i(4)))));
    e->darmar_vt->ispisi(e);
    (darmar_t5 = e->darmar_vt->vrednost(e), darmar_print_str(" = "), darmar_print_double(darmar_t5), darmar_println());
    (darmar_t6 = e->darmar_vt->dubina(e), darmar_t7 = e->darmar_vt->cvorova(e), darmar_print_str("dubina: "), darmar_print_int(darmar_t6), darmar_print_str(", cvorova: "), darmar_print_int(darmar_t7), darmar_println());
    struct Izraz* s = (struct Izraz*)((darmar_t8 = (struct Izraz*)(Broj__new__i(2)), Stepen__new__5Izraz5Izraz(darmar_t8, (struct Izraz*)(Broj__new__i(10)))));
    s->darmar_vt->ispisi(s);
    (darmar_t9 = s->darmar_vt->vrednost(s), darmar_print_str(" = "), darmar_print_double(darmar_t9), darmar_println());
    struct Izraz* s2 = (struct Izraz*)((darmar_t10 = (struct Izraz*)(Broj__new__i(2)), Stepen__new__5Izraz5Izraz(darmar_t10, (struct Izraz*)(Broj__new__i(-(2))))));
    s2->darmar_vt->ispisi(s2);
    (darmar_t11 = s2->darmar_vt->vrednost(s2), darmar_print_str(" = "), darmar_print_double(darmar_t11), darmar_println());
    struct Stek* st = Stek__new();
    Stek__stavi__i(st, 3);
    Stek__stavi__i(st, 4);
    Stek__primeni__i(st, 1);
    Stek__stavi__d(st, 5.0);
    Stek__primeni__i(st, 3);
    Stek__stavi__i(st, 2);
    Stek__primeni__i(st, 2);
    (darmar_t12 = Stek__vrh(st), darmar_t13 = Stek__velicina(st), darmar_print_str("stek: "), darmar_print_double(darmar_t12), darmar_print_str(", velicina "), darmar_print_int(darmar_t13), darmar_println());
    Stek__primeni__i(st, 1);
    (darmar_print_str("primena na premalom steku: "), darmar_print_int(st->greske), darmar_println());
    (darmar_print_str("-7 / 2 = "), darmar_print_int(darmar_div((-(7)), 2)), darmar_print_str(", -7 % 2 = "), darmar_print_int(darmar_mod((-(7)), 2)), darmar_print_str(", 7 % -2 = "), darmar_print_int(darmar_mod(7, (-(2)))), darmar_println());
    (darmar_print_str("(int) -3.7 = "), darmar_print_int((int32_t)((-(3.7)))), darmar_print_str(", (int) 3.99 = "), darmar_print_int((int32_t)(3.99)), darmar_println());
    (darmar_print_str("(double) 7 / 2 = "), darmar_print_double((double)(7) / (double)(2)), darmar_print_str(", (double) (7 / 2) = "), darmar_print_double((double)(darmar_div(7, 2))), darmar_println());
    for (int32_t n = 10; n <= 14; n++) {
        (darmar_t14 = Kalkulator__faktorijel__i(n), darmar_print_int(n), darmar_print_str("! = "), darmar_print_int(darmar_t14), darmar_println());
    }
    (darmar_print_str("max + 1 = "), darmar_print_int(2147483647 + 1), darmar_println());
    (darmar_t15 = Kalkulator__stepen__ii(3, 4), darmar_t16 = Kalkulator__stepen__di(1.5, 3), darmar_print_str("stepen(3, 4) = "), darmar_print_int(darmar_t15), darmar_print_str(", stepen(1.5, 3) = "), darmar_print_double(darmar_t16), darmar_println());
    (darmar_t17 = Kalkulator__koren__d((double)(2)), darmar_t18 = Kalkulator__koren__d(144.0), darmar_print_str("koren(2) = "), darmar_print_double(darmar_t17), darmar_print_str(", koren(144) = "), darmar_print_double(darmar_t18), darmar_println());
    (darmar_t19 = Kalkulator__abs__i(-(5)), darmar_t20 = Kalkulator__abs__d(-(2.5)), darmar_print_str("abs(-5) = "), darmar_print_int(darmar_t19), darmar_print_str(", abs(-2.5) = "), darmar_print_double(darmar_t20), darmar_println());
    (darmar_t21 = Kalkulator__nzd__ii(1071, 462), darmar_print_str("nzd(1071, 462) = "), darmar_print_int(darmar_t21), darmar_println());
    darmar_print_str("prosti do 50:");
    for (int32_t i = 2; i < 50; i++) {
        if ((i > 2) && (darmar_mod(i, 2) == 0)) {
            continue;
        }
        if (!(Kalkulator__jeProst__i(i))) {
            continue;
        }
        (darmar_print_str(" "), darmar_print_int(i));
    }
    darmar_println();
    int32_t d = 0;
    if ((d != 0) && (darmar_div(10, d) > 1)) {
        (darmar_print_str("ne sme"), darmar_println());
    }
    if ((d == 0) || (darmar_div(10, d) > 1)) {
        (darmar_print_str("kratko spajanje"), darmar_println());
    }
    int32_t prvi = 0;
    int32_t k = 1;
    while (1) {
        k++;
        if ((k * k) > 500) {
            prvi = k;
            break;
        }
    }
    (darmar_print_str("prvi k sa k*k > 500: "), darmar_print_int(prvi), darmar_println());
    struct Brojac* b = Brojac__new();
    b->zbir = 10;
    (darmar_t22 = b->zbir, b->zbir = darmar_t22 + Brojac__sledeci(b));
    (darmar_print_str("zbir: "), darmar_print_int(b->zbir), darmar_print_str(", koraka: "), darmar_print_int(b->koraka), darmar_println());
    (darmar_t23 = Brojac__sledeci(b), darmar_t24 = Brojac__sledeci(b), darmar_t25 = b->zbir, darmar_print_str("redosled: "), darmar_print_int(darmar_t23), darmar_print_str(" "), darmar_print_int(darmar_t24), darmar_print_str(" "), darmar_print_int(darmar_t25), darmar_println());
}

int32_t Kalkulator__faktorijel__i(int32_t n) {
    int32_t r = 1;
    for (int32_t i = 2; i <= n; i++) {
        r = r * i;
    }
    return r;
}

int32_t Kalkulator__stepen__ii(int32_t osnova, int32_t n) {
    int32_t r = 1;
    for (int32_t i = 0; i < n; i++) {
        r = r * osnova;
    }
    return r;
}

double Kalkulator__stepen__di(double osnova, int32_t n) {
    double r = (double)(1);
    int32_t m = n;
    if (n < 0) {
        m = -(n);
    }
    for (int32_t i = 0; i < m; i++) {
        r = r * osnova;
    }
    if (n < 0) {
        return (double)(1) / r;
    }
    return r;
}

int32_t Kalkulator__abs__i(int32_t x) {
    if (x < 0) {
        return -(x);
    }
    return x;
}

double Kalkulator__abs__d(double x) {
    if (x < (double)(0)) {
        return -(x);
    }
    return x;
}

double Kalkulator__koren__d(double x) {
    double r = x;
    int32_t koraci = 0;
    while (koraci < 100) {
        double novi = (r + (x / r)) / (double)(2);
        if (Kalkulator__abs__d(novi - r) < 1.0E-12) {
            r = novi;
            break;
        }
        r = novi;
        koraci++;
    }
    return r;
}

int32_t Kalkulator__nzd__ii(int32_t a, int32_t b) {
    if (b == 0) {
        return a;
    }
    return Kalkulator__nzd__ii(b, darmar_mod(a, b));
}

int Kalkulator__jeProst__i(int32_t n) {
    for (int32_t d = 2; (d * d) <= n; d++) {
        if (darmar_mod(n, d) == 0) {
            return 0;
        }
    }
    return 1;
}

void Izraz__init(struct Izraz* this) {
}

struct Izraz* Izraz__new(void) {
    struct Izraz* this = darmar_new(sizeof(struct Izraz));
    this->darmar_vt = &Izraz__vt;
    Izraz__init(this);
    return this;
}

double Izraz__vrednost(struct Izraz* this) {
    return (double)(0);
}

int32_t Izraz__dubina(struct Izraz* this) {
    return 1;
}

int32_t Izraz__cvorova(struct Izraz* this) {
    return 1;
}

void Izraz__ispisi(struct Izraz* this) {
}

void Broj__init__i(struct Broj* this, int32_t v) {
    Izraz__init((struct Izraz*)this);
    this->v = (double)(v);
    this->ceo = 1;
}

struct Broj* Broj__new__i(int32_t v) {
    struct Broj* this = darmar_new(sizeof(struct Broj));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Broj__vt;
    Broj__init__i(this, v);
    return this;
}

void Broj__init__d(struct Broj* this, double v) {
    Izraz__init((struct Izraz*)this);
    this->v = v;
}

struct Broj* Broj__new__d(double v) {
    struct Broj* this = darmar_new(sizeof(struct Broj));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Broj__vt;
    Broj__init__d(this, v);
    return this;
}

double Broj__vrednost(struct Izraz* darmar_self) {
    struct Broj* this = (struct Broj*)darmar_self;
    return this->v;
}

void Broj__ispisi(struct Izraz* darmar_self) {
    struct Broj* this = (struct Broj*)darmar_self;
    if (this->ceo) {
        darmar_print_int((int32_t)(this->v));
    } else {
        darmar_print_double(this->v);
    }
}

void Binarni__init__5Izraz5Izraz(struct Binarni* this, struct Izraz* levi, struct Izraz* desni) {
    Izraz__init((struct Izraz*)this);
    this->levi = levi;
    this->desni = desni;
}

struct Binarni* Binarni__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni) {
    struct Binarni* this = darmar_new(sizeof(struct Binarni));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Binarni__vt;
    Binarni__init__5Izraz5Izraz(this, levi, desni);
    return this;
}

int32_t Binarni__dubina(struct Izraz* darmar_self) {
    struct Binarni* this = (struct Binarni*)darmar_self;
    struct Izraz* darmar_t1;
    struct Izraz* darmar_t2;
    int32_t l = (darmar_t1 = this->levi, darmar_t1->darmar_vt->dubina(darmar_t1));
    int32_t d = (darmar_t2 = this->desni, darmar_t2->darmar_vt->dubina(darmar_t2));
    if (l > d) {
        return 1 + l;
    }
    return 1 + d;
}

int32_t Binarni__cvorova(struct Izraz* darmar_self) {
    struct Binarni* this = (struct Binarni*)darmar_self;
    int32_t darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (1 + (darmar_t2 = this->levi, darmar_t2->darmar_vt->cvorova(darmar_t2))), (darmar_t1 + (darmar_t3 = this->desni, darmar_t3->darmar_vt->cvorova(darmar_t3))));
}

void Binarni__znak(struct Binarni* this) {
    darmar_print_str(" \? ");
}

void Binarni__ispisi(struct Izraz* darmar_self) {
    struct Binarni* this = (struct Binarni*)darmar_self;
    struct Izraz* darmar_t1;
    struct Izraz* darmar_t2;
    darmar_print_str("(");
    (darmar_t1 = this->levi, darmar_t1->darmar_vt->ispisi(darmar_t1));
    ((const Binarni__vtable*)((struct Izraz*)this)->darmar_vt)->znak(this);
    (darmar_t2 = this->desni, darmar_t2->darmar_vt->ispisi(darmar_t2));
    darmar_print_str(")");
}

void Zbir__init__5Izraz5Izraz(struct Zbir* this, struct Izraz* levi, struct Izraz* desni) {
    Binarni__init__5Izraz5Izraz((struct Binarni*)this, levi, desni);
}

struct Zbir* Zbir__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni) {
    struct Zbir* this = darmar_new(sizeof(struct Zbir));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Zbir__vt;
    Zbir__init__5Izraz5Izraz(this, levi, desni);
    return this;
}

double Zbir__vrednost(struct Izraz* darmar_self) {
    struct Zbir* this = (struct Zbir*)darmar_self;
    double darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (darmar_t2 = this->super.levi, darmar_t2->darmar_vt->vrednost(darmar_t2)), (darmar_t1 + (darmar_t3 = this->super.desni, darmar_t3->darmar_vt->vrednost(darmar_t3))));
}

void Zbir__znak(struct Binarni* darmar_self) {
    struct Zbir* this = (struct Zbir*)darmar_self;
    darmar_print_str(" + ");
}

void Razlika__init__5Izraz5Izraz(struct Razlika* this, struct Izraz* levi, struct Izraz* desni) {
    Binarni__init__5Izraz5Izraz((struct Binarni*)this, levi, desni);
}

struct Razlika* Razlika__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni) {
    struct Razlika* this = darmar_new(sizeof(struct Razlika));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Razlika__vt;
    Razlika__init__5Izraz5Izraz(this, levi, desni);
    return this;
}

double Razlika__vrednost(struct Izraz* darmar_self) {
    struct Razlika* this = (struct Razlika*)darmar_self;
    double darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (darmar_t2 = this->super.levi, darmar_t2->darmar_vt->vrednost(darmar_t2)), (darmar_t1 - (darmar_t3 = this->super.desni, darmar_t3->darmar_vt->vrednost(darmar_t3))));
}

void Razlika__znak(struct Binarni* darmar_self) {
    struct Razlika* this = (struct Razlika*)darmar_self;
    darmar_print_str(" - ");
}

void Proizvod__init__5Izraz5Izraz(struct Proizvod* this, struct Izraz* levi, struct Izraz* desni) {
    Binarni__init__5Izraz5Izraz((struct Binarni*)this, levi, desni);
}

struct Proizvod* Proizvod__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni) {
    struct Proizvod* this = darmar_new(sizeof(struct Proizvod));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Proizvod__vt;
    Proizvod__init__5Izraz5Izraz(this, levi, desni);
    return this;
}

double Proizvod__vrednost(struct Izraz* darmar_self) {
    struct Proizvod* this = (struct Proizvod*)darmar_self;
    double darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (darmar_t2 = this->super.levi, darmar_t2->darmar_vt->vrednost(darmar_t2)), (darmar_t1 * (darmar_t3 = this->super.desni, darmar_t3->darmar_vt->vrednost(darmar_t3))));
}

void Proizvod__znak(struct Binarni* darmar_self) {
    struct Proizvod* this = (struct Proizvod*)darmar_self;
    darmar_print_str(" * ");
}

void Kolicnik__init__5Izraz5Izraz(struct Kolicnik* this, struct Izraz* levi, struct Izraz* desni) {
    Binarni__init__5Izraz5Izraz((struct Binarni*)this, levi, desni);
}

struct Kolicnik* Kolicnik__new__5Izraz5Izraz(struct Izraz* levi, struct Izraz* desni) {
    struct Kolicnik* this = darmar_new(sizeof(struct Kolicnik));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Kolicnik__vt;
    Kolicnik__init__5Izraz5Izraz(this, levi, desni);
    return this;
}

double Kolicnik__vrednost(struct Izraz* darmar_self) {
    struct Kolicnik* this = (struct Kolicnik*)darmar_self;
    double darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (darmar_t2 = this->super.levi, darmar_t2->darmar_vt->vrednost(darmar_t2)), (darmar_t1 / (darmar_t3 = this->super.desni, darmar_t3->darmar_vt->vrednost(darmar_t3))));
}

void Kolicnik__znak(struct Binarni* darmar_self) {
    struct Kolicnik* this = (struct Kolicnik*)darmar_self;
    darmar_print_str(" / ");
}

void Stepen__init__5Izraz5Izraz(struct Stepen* this, struct Izraz* osnova, struct Izraz* izlozilac) {
    Binarni__init__5Izraz5Izraz((struct Binarni*)this, osnova, izlozilac);
}

struct Stepen* Stepen__new__5Izraz5Izraz(struct Izraz* osnova, struct Izraz* izlozilac) {
    struct Stepen* this = darmar_new(sizeof(struct Stepen));
    ((struct Izraz*)this)->darmar_vt = (const Izraz__vtable*)&Stepen__vt;
    Stepen__init__5Izraz5Izraz(this, osnova, izlozilac);
    return this;
}

double Stepen__vrednost(struct Izraz* darmar_self) {
    struct Stepen* this = (struct Stepen*)darmar_self;
    double darmar_t1;
    struct Izraz* darmar_t2;
    struct Izraz* darmar_t3;
    return (darmar_t1 = (darmar_t2 = this->super.levi, darmar_t2->darmar_vt->vrednost(darmar_t2)), Kalkulator__stepen__di(darmar_t1, (int32_t)((darmar_t3 = this->super.desni, darmar_t3->darmar_vt->vrednost(darmar_t3)))));
}

void Stepen__znak(struct Binarni* darmar_self) {
    struct Stepen* this = (struct Stepen*)darmar_self;
    darmar_print_str(" ^ ");
}

int32_t Stepen__dubina(struct Izraz* darmar_self) {
    struct Stepen* this = (struct Stepen*)darmar_self;
    return 2;
}

void Element__init__d7Element(struct Element* this, double vrednost, struct Element* ispod) {
    this->vrednost = vrednost;
    this->ispod = ispod;
}

struct Element* Element__new__d7Element(double vrednost, struct Element* ispod) {
    struct Element* this = darmar_new(sizeof(struct Element));
    Element__init__d7Element(this, vrednost, ispod);
    return this;
}

void Stek__init(struct Stek* this) {
}

struct Stek* Stek__new(void) {
    struct Stek* this = darmar_new(sizeof(struct Stek));
    Stek__init(this);
    return this;
}

void Stek__stavi__d(struct Stek* this, double x) {
    this->vrh = Element__new__d7Element(x, this->vrh);
    this->velicina++;
}

void Stek__stavi__i(struct Stek* this, int32_t x) {
    (darmar_print_str("[int "), darmar_print_int(x), darmar_print_str("] "));
    Stek__stavi__d(this, (double)(x));
}

double Stek__skini(struct Stek* this) {
    double x = this->vrh->vrednost;
    this->vrh = this->vrh->ispod;
    this->velicina--;
    return x;
}

double Stek__vrh(struct Stek* this) {
    return this->vrh->vrednost;
}

int32_t Stek__velicina(struct Stek* this) {
    return this->velicina;
}

void Stek__primeni__i(struct Stek* this, int32_t op) {
    if (this->velicina < 2) {
        this->greske++;
        return;
    }
    double b = Stek__skini(this);
    double a = Stek__skini(this);
    if (op == 1) {
        Stek__stavi__d(this, a + b);
    } else if (op == 2) {
        Stek__stavi__d(this, a - b);
    } else {
        Stek__stavi__d(this, a * b);
    }
}

void Brojac__init(struct Brojac* this) {
}

struct Brojac* Brojac__new(void) {
    struct Brojac* this = darmar_new(sizeof(struct Brojac));
    Brojac__init(this);
    return this;
}

int32_t Brojac__sledeci(struct Brojac* this) {
    this->koraka++;
    this->zbir += 100;
    return this->koraka;
}

int main(void) {
    Kalkulator__main();
    return 0;
}
