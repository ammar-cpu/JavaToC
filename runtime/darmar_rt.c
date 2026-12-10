#include <stdio.h>
#include "darmar_rt.h"

void darmar_print_int(int32_t x)       { printf("%d", x); }
void darmar_print_bool(int x)          { fputs(x ? "true" : "false", stdout); }
void darmar_print_str(const char *s)   { fputs(s, stdout); }
void darmar_println(void)              { putchar('\n'); }

/* TODO: Javin format za double (Double.toString) */
void darmar_print_double(double x)     { printf("%g", x); }

void *darmar_new(size_t size) {
    void *p = calloc(1, size);
    if (!p) { fputs("darmar: nema memorije\n", stderr); exit(1); }
    return p;
}
