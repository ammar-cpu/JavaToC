
#include "darmar_rt.h"

void Promenljive__main(void) {
    int32_t a = 17;
    int32_t b = 5;

    darmar_print_int(a + b);
    darmar_println();
    darmar_print_int(a - b);
    darmar_println();
    darmar_print_int(a * b);
    darmar_println();
    darmar_print_int(a / b);
    darmar_println();
    darmar_print_int(a % b);
    darmar_println();
    darmar_print_int(-a / b);
    darmar_println();
    darmar_print_int(-a % b);
    darmar_println();

    double x = 2.5;
    double y = (double)(a);
    darmar_print_double(x * (double)(2));
    darmar_println();
    darmar_print_double(y / (double)(4));
    darmar_println();
    darmar_print_double((double)(a) / 2.0);
    darmar_println();
    darmar_print_double(0.1 + 0.2);
    darmar_println();
    darmar_print_double(1.0 / (double)(3));
    darmar_println();
    darmar_print_double(10000000.0 + 0.5);
    darmar_println();
    darmar_print_int((int32_t)(3.99));
    darmar_println();
    darmar_print_int((int32_t)(-3.99));
    darmar_println();
    darmar_print_double((double)(a));
    darmar_println();

    int t = a > b;
    int f = a == b;
    darmar_print_bool(t);
    darmar_println();
    darmar_print_bool(f);
    darmar_println();
    darmar_print_bool(t && !f);
    darmar_println();
    darmar_print_bool(f || a != b);
    darmar_println();

    int32_t c;
    c = 10;
    c += 5;
    c -= 3;
    c++;
    c++;
    c--;
    darmar_print_int(c);
    darmar_println();

    double d = (double)(1);
    d += 0.5;
    d -= 0.25;
    d++;
    darmar_print_double(d);
    darmar_println();

    int32_t max = 2147483647;
    max++;
    darmar_print_int(max);
    darmar_println();
    darmar_print_int(2147483647 + 1);

    darmar_print_str("a = ");
    darmar_print_int(a);
    darmar_println();

    darmar_print_str("a + b = ");
    darmar_print_int(a + b);
    darmar_print_str(", x = ");
    darmar_print_double(x);
    darmar_print_str(", t = ");
    darmar_print_bool(t);
    darmar_println();

    darmar_print_str("navodnici \" i \\ kosa crta\tposle taba");
    darmar_println();
}

int main(void) {
    Promenljive__main();
    return 0;
}