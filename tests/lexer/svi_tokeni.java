// Lexer test: every token kind in the subset plus boundary cases.
// Not a valid program. Check with: ./darmar tests/lexer/svi_tokeni.java --tokens
// Expected tokens are noted where they are not obvious.

// Keywords
class extends public private static void int double boolean
if else while for break continue return new this super null true false

// Keyword as a prefix or with different case: all IDENT
classA iff int2 newer _this nullable true_ False Class whileLoop returned superb

// Plain identifiers, including names that are not keywords in Darmar
x _ _x x_1 camelCase ALL_CAPS String System out print println args

// Java keywords outside the subset; expected token depends on how we decide to reject them
switch do char goto

// Integer literals
0 7 42 2147483647

// Double literals: each one is a single DOUBLE, not INT DOT INT
3.14 0.5 1.0 10.25

// IDENT DOT IDENT, not a number
a.b x1.y2

// IDENT DOT IDENT DOT IDENT LPAREN RPAREN SEMI
System.out.println();

// String literals
""
"hello"
"a \"quoted\" word"
"tab\there\nnewline"
"backslash \\"
"\\"
"// not a comment"
"/* not a comment */"
"Povrsina: " + p + ", ok: " + ok

// Operators
+ - * / % = += -= ++ -- == != < <= > >= && || !

// Separators
( ) { } [ ] ; , .

// Operators without spaces
a<=b a<b a>=b a>b a==b a!=b a=b
x++ x-- x+=1 x-=1 a&&b a||b !ok

// LE vs LT ASSIGN
a <= b a < = b

// IDENT PLUS_ASSIGN MINUS INT
x+=-1

// IDENT INC PLUS IDENT (longest match takes ++ first)
a+++b

// IDENT MINUS MINUS IDENT, then IDENT DEC IDENT
a - -b a--b

// IDENT EQ ASSIGN IDENT
a===b

// NOT NOT IDENT, then IDENT AND NOT IDENT
!!ok a&&!b

// Comments: nothing on the next lines should show up in --tokens
/**/
/***/
/* one line */
/* multi
   line */
/* contains // a line comment */
/* contains * and / separately */
// contains /* a block comment start

// Block comments do not nest: only IDENT after
/* outer /* inner */ after

// IDENT IDENT
a/*inline*/b

// IDENT DIV IDENT
a / b

// IDENT, the rest of the line is a comment
a//b

// Brackets appear only in the main signature
public static void main(String[] args) { }
