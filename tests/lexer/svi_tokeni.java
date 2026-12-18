// Test leksera: sve vrste tokena i granicni slucajevi.
// Nije ispravan program, proverava se sa: ./darmar tests/lexer/svi_tokeni.java --tokens

// kljucne reci
class extends public private static void int double boolean
if else while for break continue return new this super null true false

// sve IDENT
classA iff int2 newer _this nullable true_ False Class whileLoop returned superb

// obicni identifikatori, i imena koja kod nas nisu kljucne reci
x _ _x x_1 camelCase ALL_CAPS String System out print println args

// kljucne reci Jave van podskupa, token zavisi od odluke kako ih odbijamo
switch do char goto

// celi brojevi
0 7 42 2147483647

// svaki je jedan DOUBLE_LIT, ne INT_LIT DOT INT_LIT
3.14 0.5 1.0 10.25

// IDENT DOT IDENT, nije broj
a.b x1.y2

// IDENT DOT IDENT DOT IDENT LPAREN RPAREN SEMI
System.out.println();

// stringovi
""
"hello"
"a \"quoted\" word"
"tab\there\nnewline"
"backslash \\"
"\\"
"// not a comment"
"/* not a comment */"
"Povrsina: " + p + ", ok: " + ok

// operatori
+ - * / % = += -= ++ -- == != < <= > >= && || !

// separatori
( ) { } [ ] ; , .

// operatori bez razmaka
a<=b a<b a>=b a>b a==b a!=b a=b
x++ x-- x+=1 x-=1 a&&b a||b !ok

// LE, pa LT ASSIGN
a <= b a < = b

// IDENT PLUS_ASSIGN MINUS INT_LIT
x+=-1

// IDENT INC PLUS IDENT, najduze poklapanje uzima ++
a+++b

// IDENT MINUS MINUS IDENT, pa IDENT DEC IDENT
a - -b a--b

// IDENT EQ ASSIGN IDENT
a===b

// NOT NOT IDENT, pa IDENT AND NOT IDENT
!!ok a&&!b

// komentari, nista odavde ne sme da se pojavi u --tokens
/**/
/***/
/* jedan red */
/* vise
   redova */
/* sadrzi // linijski komentar */
/* sadrzi * i / odvojeno */
// sadrzi /* pocetak blok komentara

// blok komentari se ne ugnezdavaju, ostaje samo IDENT posle
/* spoljni /* unutrasnji */ posle

// IDENT IDENT
a/*usred*/b

// IDENT DIV IDENT
a / b

// IDENT, ostatak reda je komentar
a//b

// zagrade [] postoje samo u potpisu main
public static void main(String[] args) { }
