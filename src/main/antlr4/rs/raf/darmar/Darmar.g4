grammar Darmar;

// Prati odeljke Leksika i Sintaksa u docs/jezik.md.

program : klasa+ EOF ;

klasa : CLASS IDENT (EXTENDS IDENT)? LBRACE clan* RBRACE ;

clan : main | polje | konstruktor | metoda ;

modifikator : PUBLIC | PRIVATE | STATIC ;

polje       : modifikator* tip IDENT (ASSIGN izraz)? SEMI ;
konstruktor : modifikator* IDENT LPAREN parametri? RPAREN blok ;
metoda      : modifikator* (tip | VOID) IDENT LPAREN parametri? RPAREN blok ;

// String i main su obicni IDENT, pa AstBuilder proverava imena
main : modifikator* VOID IDENT LPAREN IDENT LBRACK RBRACK IDENT RPAREN blok ;

parametri : parametar (COMMA parametar)* ;
parametar : tip IDENT ;
tip       : INT | DOUBLE | BOOLEAN | IDENT ;

blok : LBRACE naredba* RBRACE ;

naredba
    : blok                                                         # BlokNaredba
    | tip IDENT (ASSIGN izraz)? SEMI                               # Deklaracija
    | prosta SEMI                                                  # ProstaNaredba
    | IF LPAREN izraz RPAREN naredba (ELSE naredba)?               # If
    | WHILE LPAREN izraz RPAREN naredba                            # While
    | FOR LPAREN forInit? SEMI izraz? SEMI prosta? RPAREN naredba  # For
    | BREAK SEMI                                                   # Break
    | CONTINUE SEMI                                                # Continue
    | RETURN izraz? SEMI                                           # Return
    | SUPER LPAREN argumenti? RPAREN SEMI                          # SuperKonstruktor
    ;

// new mora pre poziva: za "new A();" vaze obe, a ANTLR bira prvu
prosta
    : cilj op=(ASSIGN | PLUS_ASSIGN | MINUS_ASSIGN) izraz  # Dodela
    | cilj op=(INC | DEC)                                  # IncDec
    | NEW IDENT LPAREN argumenti? RPAREN                   # NewNaredba
    | poziv                                                # PozivNaredba
    ;

forInit : tip IDENT ASSIGN izraz | prosta ;
cilj    : IDENT | postfiks DOT IDENT ;
poziv   : postfiks ;   // da se zavrsava pozivom proverava AstBuilder

// Prioritet ide od prve alternative ka poslednjoj, kao tabela u jezik.md
izraz
    : postfiks                                 # Jednostavan
    | op=(MINUS | NOT) izraz                   # Unarni
    | LPAREN uTip=(INT | DOUBLE) RPAREN izraz  # Kast
    | izraz op=(MUL | DIV | MOD) izraz         # Binarni
    | izraz op=(PLUS | MINUS) izraz            # Binarni
    | izraz op=(LT | LE | GT | GE) izraz       # Binarni
    | izraz op=(EQ | NE) izraz                 # Binarni
    | izraz op=AND izraz                       # Binarni
    | izraz op=OR izraz                        # Binarni
    ;

postfiks : primarni (DOT IDENT (LPAREN argumenti? RPAREN)?)* ;

primarni
    : INT_LIT                                   # IntLiteral
    | DOUBLE_LIT                                # DoubleLiteral
    | STRING_LIT                                # StringLiteral
    | (TRUE | FALSE)                            # BoolLiteral
    | NULL                                      # NullLiteral
    | THIS                                      # This
    | IDENT                                     # Ime
    | IDENT LPAREN argumenti? RPAREN            # PozivMetode
    | SUPER DOT IDENT LPAREN argumenti? RPAREN  # SuperPoziv
    | NEW IDENT LPAREN argumenti? RPAREN        # New
    | LPAREN izraz RPAREN                       # Zagrade
    ;

argumenti : izraz (COMMA izraz)* ;

// Kljucne reci moraju pre IDENT: kad je poklapanje iste duzine, pobedjuje ranije pravilo.
CLASS    : 'class' ;
EXTENDS  : 'extends' ;
PUBLIC   : 'public' ;
PRIVATE  : 'private' ;
STATIC   : 'static' ;
VOID     : 'void' ;
INT      : 'int' ;
DOUBLE   : 'double' ;
BOOLEAN  : 'boolean' ;
IF       : 'if' ;
ELSE     : 'else' ;
WHILE    : 'while' ;
FOR      : 'for' ;
BREAK    : 'break' ;
CONTINUE : 'continue' ;
RETURN   : 'return' ;
NEW      : 'new' ;
THIS     : 'this' ;
SUPER    : 'super' ;
NULL     : 'null' ;
TRUE     : 'true' ;
FALSE    : 'false' ;

// Kljucne reci Jave van podskupa: nijedno pravilo ih ne koristi, pa ih parser odbija
RESERVED : 'abstract' | 'assert' | 'byte' | 'case' | 'catch' | 'char' | 'const' | 'default' | 'do'
         | 'enum' | 'final' | 'finally' | 'float' | 'goto' | 'implements' | 'import' | 'instanceof'
         | 'interface' | 'long' | 'native' | 'package' | 'protected' | 'short' | 'strictfp' | 'switch'
         | 'synchronized' | 'throw' | 'throws' | 'transient' | 'try' | 'volatile' | '_' ;

DOUBLE_LIT : DIGIT+ '.' DIGIT+ ;
INT_LIT    : '0' | [1-9] DIGIT* ;   // bez vodecih nula: 010 je u Javi oktalni broj
STRING_LIT : '"' ( '\\' [nt"\\] | ~["\\\r\n] )* '"' ;

IDENT : (LETTER | '_') (LETTER | DIGIT | '_')* ;

PLUS_ASSIGN  : '+=' ;
MINUS_ASSIGN : '-=' ;
INC    : '++' ;
DEC    : '--' ;
EQ     : '==' ;
NE     : '!=' ;
LE     : '<=' ;
GE     : '>=' ;
AND    : '&&' ;
OR     : '||' ;
PLUS   : '+' ;
MINUS  : '-' ;
MUL    : '*' ;
DIV    : '/' ;
MOD    : '%' ;
ASSIGN : '=' ;
LT     : '<' ;
GT     : '>' ;
NOT    : '!' ;

LPAREN : '(' ;
RPAREN : ')' ;
LBRACE : '{' ;
RBRACE : '}' ;
LBRACK : '[' ;
RBRACK : ']' ;
SEMI   : ';' ;
COMMA  : ',' ;
DOT    : '.' ;

WS      : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;

fragment LETTER : [a-zA-Z] ;
fragment DIGIT  : [0-9] ;
