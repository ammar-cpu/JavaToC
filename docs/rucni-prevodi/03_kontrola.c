/* Rucni prevod tests/valid/03_kontrola.java.
   if, while, for, break i continue se pisu isto kao u Javi.
   true i false su 1 i 0, jer je boolean -> int. */
#include "darmar_rt.h"

void Kontrola__main(void) {
    int32_t n = 7;
    if (n % 2 == 0) {
        darmar_print_str("paran");
        darmar_println();
    } else {
        darmar_print_str("neparan");
        darmar_println();
    }

    if (n > 10) {
        darmar_print_str("veliki");
        darmar_println();
    } else if (n > 5) {
        darmar_print_str("srednji");
        darmar_println();
    } else {
        darmar_print_str("mali");
        darmar_println();
    }

    int32_t i = 0;
    int32_t suma = 0;
    while (i < 10) {
        suma += i;
        i++;
    }
    darmar_print_int(suma);
    darmar_println();

    for (int32_t j = 0; j < 5; j++) {
        darmar_print_int(j);
        darmar_print_str(" ");
    }
    darmar_println();

    int32_t k = 0;
    for (; k < 100; k++) {
        if (k == 3) continue;
        if (k == 6) break;
        darmar_print_int(k);
    }
    darmar_println();
    darmar_print_int(k);
    darmar_println();

    int32_t red = 1;
    while (red <= 3) {
        int32_t kol = 1;
        while (kol <= red) {
            darmar_print_str("*");
            kol++;
        }
        darmar_println();
        red++;
    }

    for (int32_t a = 1; a <= 3; a++) {
        for (int32_t b = 1; b <= 3; b++) {
            if (b == 2) continue;
            if (a == 3) break;
            darmar_print_int(a * 10 + b);
            darmar_println();
        }
    }

    int32_t x = 0;
    while (1) {
        x += 7;
        if (x > 30) break;
    }
    darmar_print_int(x);
    darmar_println();

    int32_t y = 5;
    if (y > 0 && 10 / y == 2) {
        darmar_print_str("kratko spajanje radi");
        darmar_println();
    }
    int32_t z = 0;
    if (z != 0 && 10 / z == 1) {
        darmar_print_str("ne sme");
        darmar_println();
    }
    if (z == 0 || 10 / z == 1) {
        darmar_print_str("ili isto");
        darmar_println();
    }
}

int main(void) {
    Kontrola__main();
    return 0;
}