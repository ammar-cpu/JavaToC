# AST i ugovor izmedju faza

Kod je u `src/main/java/rs/raf/darmar/ast/` (cvorovi) i `semantic/` (tipovi i simboli).

Pravilo: **AstBuilder** popunjava sintaksna polja, **semantika** popunjava polja oznacena
komentarom `// popunjava semantika`, a **generator** samo cita i nista ne zakljucuje sam.

## Java -> AST

| Java | AST cvor |
|---|---|
| `class B extends A { ... }` | `ClassDecl(name, superName, fields, constructors, methods)` |
| `private int x = 5;` | `FieldDecl(modifiers, type, name, init)` |
| `B(int a) { super(a); ... }` | `ConstructorDecl(..., superCall, body)` |
| `static double f(int a) { ... }` | `MethodDecl(modifiers, returnType, name, params, body)` |
| `int x = 1;` | `VarDeclStmt` |
| `x = e;` `x += e;` `x -= e;` | `AssignStmt(target, op, value)` |
| `x++;` `x--;` | `IncDecStmt(target, op)` |
| `if`, `while`, `for`, `break`, `continue`, `return`, `{}` | `IfStmt`, `WhileStmt`, `ForStmt`, `BreakStmt`, `ContinueStmt`, `ReturnStmt`, `Block` |
| `f(1);` kao naredba | `ExprStmt(MethodCall)` |
| `42`, `3.14`, `true`, `"tekst"`, `null`, `this` | `IntLit`, `DoubleLit`, `BoolLit`, `StringLit`, `NullLit`, `ThisExpr` |
| `x` | `Name` |
| `p.x` | `FieldAccess(target, name)` |
| `f(a)`, `p.f(a)`, `super.f(a)` | `MethodCall(target, onSuper, name, args)` |
| `System.out.println(x)` | `MethodCall` sa target `FieldAccess(Name System, out)` |
| `new B(1)` | `NewExpr(className, args)` |
| `-x`, `!b` | `Unary` |
| `a + b`, `a < b`, `a && b` ... | `Binary` |
| `(int) d` | `Cast` |

Dodela i `++`/`--` su naredbe, ne izrazi, pa ne postoje kao `Expr`.

## Sta semantika upisuje (odeljak 6 plana)

| Gde | Polje | Znacenje |
|---|---|---|
| svaki `Expr` | `type` | `Type.INT`, `DOUBLE`, `BOOLEAN`, `NULL`, `STRING` (spajanje u ispisu) ili `klasa.type` |
| svaki `Expr` | `implicitTo` | ciljni tip implicitne konverzije (int u double, potklasa u nadklasu), inace null |
| `Name` | `kind` + `var` / `field` / `cls` | lokalna, parametar, polje (`field.owner` = klasa deklaracije) ili ime klase |
| `FieldAccess` | `field` | polje i klasa u kojoj je deklarisano |
| `MethodCall` | `method`, `kind` | izabrana metoda; `VIRTUAL`, `DIRECT` (static, private, `super.m()`), `PRINT`, `PRINTLN` |
| `NewExpr` | `cls`, `ctor` | klasa i izabrani konstruktor |
| `SuperCtorCall` | `ctor` | izabrani konstruktor roditelja |
| `ConstructorDecl` | `superCall` | dopunjen sa `super()` ako ga nema, a klasa ima roditelja |
| `ClassDecl` | `constructors` | dodat `synthetic` podrazumevani konstruktor ako ga nema |
| deklaracije | `info` | `ClassInfo`, `MethodInfo`, `FieldInfo`, `VarInfo` |
| `TypeNode` | `resolved` | razresen `Type` |
| `ClassInfo` | `parent`, `fields`, `methods`, `constructors` | samo sopstveni clanovi; nasledjeni preko `parent` |
| `MethodInfo` | `overrides` | metoda roditelja koju redefinise, ili null |

Raspored structova i vtable-ova (`LayoutBuilder`) i imena C funkcija (`NameMangler`)
racuna generator iz ovih podataka.

## Predlog EBNF-a za TODO u jezik.md

```
naredba     = blok
            | tip IDENT [ "=" izraz ] ";"
            | prosta ";"
            | "if" "(" izraz ")" naredba [ "else" naredba ]
            | "while" "(" izraz ")" naredba
            | "for" "(" [ forInit ] ";" [ izraz ] ";" [ prosta ] ")" naredba
            | "break" ";" | "continue" ";"
            | "return" [ izraz ] ";"
            | "super" "(" [ argumenti ] ")" ";" ;
prosta      = cilj ( "=" | "+=" | "-=" ) izraz
            | cilj ( "++" | "--" )
            | poziv
            | "new" IDENT "(" [ argumenti ] ")" ;
forInit     = tip IDENT "=" izraz | prosta ;
cilj        = IDENT | postfiks "." IDENT ;

izraz       = ili ;
ili         = i { "||" i } ;
i           = jednakost { "&&" jednakost } ;
jednakost   = poredjenje { ( "==" | "!=" ) poredjenje } ;
poredjenje  = sabiranje { ( "<" | "<=" | ">" | ">=" ) sabiranje } ;
sabiranje   = mnozenje { ( "+" | "-" ) mnozenje } ;
mnozenje    = unarni { ( "*" | "/" | "%" ) unarni } ;
unarni      = ( "-" | "!" ) unarni | "(" ( "int" | "double" ) ")" unarni | postfiks ;
postfiks    = primarni { "." IDENT [ "(" [ argumenti ] ")" ] } ;
primarni    = INT | DOUBLE | STRING | "true" | "false" | "null" | "this"
            | IDENT [ "(" [ argumenti ] ")" ]
            | "super" "." IDENT "(" [ argumenti ] ")"
            | "new" IDENT "(" [ argumenti ] ")"
            | "(" izraz ")" ;
poziv       = postfiks ;            (* semantika proverava da se zavrsava pozivom *)
argumenti   = izraz { "," izraz } ;

main        = "public" "static" "void" "main" "(" "String" "[" "]" IDENT ")" blok ;
```
