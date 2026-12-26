#ifndef DARMAR_RT_H
#define DARMAR_RT_H

#include <stdint.h>
#include <stddef.h>   /* size_t i NULL; bez stdlib.h, da klasa abs ili exit ne smeta */

/* Runtime koji ukljucuje svaki generisani C fajl. */

void darmar_print_int(int32_t x);
void darmar_print_double(double x);   /* mora da ispisuje kao Java: 1.0, 0.1 */
void darmar_print_bool(int x);        /* true / false */
void darmar_print_str(const char *s);
void darmar_println(void);

void *darmar_new(size_t size);        /* calloc, da polja dobiju 0/false/null */

/* int / i %: u Javi je MIN_VALUE / -1 == MIN_VALUE i MIN_VALUE % -1 == 0,
   a u C-u je to nedefinisano (na x86 SIGFPE i uz -fwrapv) */
static inline int32_t darmar_div(int32_t a, int32_t b) {
    return b == -1 ? (int32_t)(0u - (uint32_t)a) : a / b;
}
static inline int32_t darmar_mod(int32_t a, int32_t b) {
    return b == -1 ? 0 : a % b;
}

#endif
