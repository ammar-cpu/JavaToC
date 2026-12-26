/* Rucni prevod tests/valid/04_staticke.java.
   Prvo idu prototipovi svih metoda, pa redosled definicija nije bitan
   (main poziva faktorijel koji je ispod njega, Staticke poziva Pomocna).
   private ne menja nista u C-u, proverava ga samo semantika. */
#include "darmar_rt.h"

void Staticke__main(void);
int32_t Staticke__faktorijel(int32_t n);
int32_t Staticke__fib(int32_t n);
int32_t Staticke__nzd(int32_t a, int32_t b);
double Staticke__stepen(double osnova, int32_t n);
int Staticke__jeProst(int32_t n);
void Staticke__pozdrav(int32_t puta);
int32_t Staticke__kvadrat(int32_t x);
double Staticke__prosek(int32_t a, int32_t b);
int32_t Staticke__apsolutno(int32_t x);
int32_t Staticke__znak(int32_t x);
int32_t Pomocna__dupliraj(int32_t x);
int32_t Pomocna__zbir(int32_t od, int32_t doBroja);

void Staticke__main(void) {
    darmar_print_int(Staticke__faktorijel(10));
    darmar_println();
    darmar_print_int(Staticke__fib(20));
    darmar_println();
    darmar_print_int(Staticke__nzd(84, 36));
    darmar_println();
    darmar_print_double(Staticke__stepen(2.0, 10));
    darmar_println();
    darmar_print_bool(Staticke__jeProst(97));
    darmar_println();
    darmar_print_bool(Staticke__jeProst(91));
    darmar_println();
    Staticke__pozdrav(3);
    darmar_print_int(Staticke__kvadrat(4) + Staticke__kvadrat(3));
    darmar_println();
    darmar_print_double(Staticke__prosek(1, 2));
    darmar_println();
    darmar_print_int(Staticke__apsolutno(-5));
    darmar_println();
    darmar_print_int(Staticke__znak(-2) + Staticke__znak(0) + Staticke__znak(9));
    darmar_println();
    darmar_print_int(Pomocna__dupliraj(21));
    darmar_println();
    darmar_print_int(Pomocna__zbir(1, 100));
    darmar_println();
}

int32_t Staticke__faktorijel(int32_t n) {
    if (n <= 1) return 1;
    return n * Staticke__faktorijel(n - 1);
}

int32_t Staticke__fib(int32_t n) {
    if (n < 2) return n;
    return Staticke__fib(n - 1) + Staticke__fib(n - 2);
}

int32_t Staticke__nzd(int32_t a, int32_t b) {
    while (b != 0) {
        int32_t t = a % b;
        a = b;
        b = t;
    }
    return a;
}

double Staticke__stepen(double osnova, int32_t n) {
    double r = (double)(1);
    for (int32_t i = 0; i < n; i++) r *= osnova;
    return r;
}

int Staticke__jeProst(int32_t n) {
    if (n < 2) return 0;
    for (int32_t d = 2; d * d <= n; d++) {
        if (n % d == 0) return 0;
    }
    return 1;
}

void Staticke__pozdrav(int32_t puta) {
    for (int32_t i = 0; i < puta; i++) {
        if (i == 2) return;
        darmar_print_str("zdravo ");
        darmar_print_int(i);
        darmar_println();
    }
}

int32_t Staticke__kvadrat(int32_t x) {
    return x * x;
}

double Staticke__prosek(int32_t a, int32_t b) {
    return (double)(a + b) / 2.0;
}

int32_t Staticke__apsolutno(int32_t x) {
    if (x < 0) {
        return -x;
    } else {
        return x;
    }
}

int32_t Staticke__znak(int32_t x) {
    if (x > 0) return 1;
    if (x < 0) return -1;
    return 0;
}

int32_t Pomocna__dupliraj(int32_t x) {
    return 2 * x;
}

int32_t Pomocna__zbir(int32_t od, int32_t doBroja) {
    int32_t s = 0;
    for (int32_t i = od; i <= doBroja; i++) s += i;
    return s;
}

int main(void) {
    Staticke__main();
    return 0;
}