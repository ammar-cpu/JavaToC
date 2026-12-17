#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "darmar_rt.h"

void darmar_print_int(int32_t x)       { printf("%d", x); }
void darmar_print_bool(int x)          { fputs(x ? "true" : "false", stdout); }
void darmar_print_str(const char *s)   { fputs(s, stdout); }
void darmar_println(void)              { putchar('\n'); }

/* Isto kao Javin Double.toString: najkraci zapis od bar 2 cifre koji se vraca
   u isti double, decimalno za 1e-3 <= |x| < 1e7, inace naucno (1.0E10). */
void darmar_print_double(double x) {
    if (isnan(x)) { fputs("NaN", stdout); return; }
    if (isinf(x)) { fputs(x > 0 ? "Infinity" : "-Infinity", stdout); return; }
    if (x == 0)   { fputs(signbit(x) ? "-0.0" : "0.0", stdout); return; }

    char buf[40];
    int prec;
    for (prec = 1; prec < 17; prec++) {           /* prec+1 cifara, pocinje od 2 kao Java */
        snprintf(buf, sizeof buf, "%.*e", prec, x);
        if (strtod(buf, NULL) == x) break;
    }
    snprintf(buf, sizeof buf, "%.*e", prec, x < 0 ? -x : x);

    char digits[20];                              /* "1.2340e+05" -> "1234", exp 5 */
    int n = 0;
    char *p = buf;
    for (; *p != 'e'; p++)
        if (*p != '.') digits[n++] = *p;
    int exp = atoi(p + 1);
    while (n > 1 && digits[n - 1] == '0') n--;
    digits[n] = '\0';

    if (x < 0) putchar('-');
    double ax = x < 0 ? -x : x;

    if (ax >= 1e-3 && ax < 1e7) {
        if (exp >= 0) {
            for (int i = 0; i <= exp; i++) putchar(i < n ? digits[i] : '0');
            putchar('.');
            if (n > exp + 1) fputs(digits + exp + 1, stdout);
            else putchar('0');
        } else {
            fputs("0.", stdout);
            for (int i = 0; i < -exp - 1; i++) putchar('0');
            fputs(digits, stdout);
        }
    } else {
        putchar(digits[0]);
        putchar('.');
        if (n > 1) fputs(digits + 1, stdout);
        else putchar('0');
        printf("E%d", exp);
    }
}

void *darmar_new(size_t size) {
    void *p = calloc(1, size);
    if (!p) { fputs("darmar: nema memorije\n", stderr); exit(1); }
    return p;
}