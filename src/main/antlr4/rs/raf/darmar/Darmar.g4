grammar Darmar;

// Privremena gramatika, samo da bi se projekat buildovao.
// Ovde ide prava gramatika podskupa Jave (pogledati docs/jezik.md).

program : EOF ;

WS      : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;
