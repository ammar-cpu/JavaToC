mvn -q package#ifndef DARMAR_RT_H
#define DARMAR_RT_H

#include <stdint.h>
#include <stdlib.h>

/* Runtime koji ukljucuje svaki generisani C fajl. */

void darmar_print_int(int32_t x);
void darmar_print_double(double x);   /* mora da ispisuje kao Java: 1.0, 0.1 */
void darmar_print_bool(int x);        /* true / false */
void darmar_print_str(const char *s);
void darmar_println(void);

void *darmar_new(size_t size);        /* calloc, da polja dobiju 0/false/null */

#endif
