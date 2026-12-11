package rs.raf.darmar.ast;

public interface AstVisitor<R> {
    // deklaracije
    R visit(Program n);
    R visit(ClassDecl n);
    R visit(FieldDecl n);
    R visit(ConstructorDecl n);
    R visit(MethodDecl n);
    R visit(Param n);
    R visit(TypeNode n);

    // naredbe
    R visit(Block n);
    R visit(VarDeclStmt n);
    R visit(AssignStmt n);
    R visit(IncDecStmt n);
    R visit(IfStmt n);
    R visit(WhileStmt n);
    R visit(ForStmt n);
    R visit(BreakStmt n);
    R visit(ContinueStmt n);
    R visit(ReturnStmt n);
    R visit(ExprStmt n);
    R visit(SuperCtorCall n);

    // izrazi
    R visit(IntLit n);
    R visit(DoubleLit n);
    R visit(BoolLit n);
    R visit(StringLit n);
    R visit(NullLit n);
    R visit(ThisExpr n);
    R visit(Name n);
    R visit(FieldAccess n);
    R visit(MethodCall n);
    R visit(NewExpr n);
    R visit(Unary n);
    R visit(Binary n);
    R visit(Cast n);
}
