package rs.raf.darmar.parser;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;
import rs.raf.darmar.DarmarBaseVisitor;
import rs.raf.darmar.DarmarParser;
import rs.raf.darmar.ast.*;
import rs.raf.darmar.error.CompileError;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class AstBuilder extends DarmarBaseVisitor<Node> {
    private final String file;
    private String currentClass;         // za proveru imena konstruktora

    public AstBuilder(String file) {
        this.file = file;
    }

    public Program build(DarmarParser.ProgramContext ctx) {
        return (Program) visit(ctx);
    }

    // pomocne

    private static int line(Token t) { return t.getLine(); }
    private static int col(Token t)  { return t.getCharPositionInLine() + 1; }   // ANTLR broji od 0

    private CompileError error(Token t, String message) {
        return new CompileError(file, line(t), col(t), message);
    }

    // null ostaje null, za opcione delove
    private Expr expr(ParserRuleContext ctx) { return ctx == null ? null : (Expr) visit(ctx); }
    private Stmt stmt(ParserRuleContext ctx) { return ctx == null ? null : (Stmt) visit(ctx); }

    private List<Expr> args(DarmarParser.ArgumentiContext ctx) {
        List<Expr> out = new ArrayList<>();
        if (ctx != null) for (var e : ctx.izraz()) out.add(expr(e));
        return out;
    }

    private List<Param> params(DarmarParser.ParametriContext ctx) {
        List<Param> out = new ArrayList<>();
        if (ctx != null) for (var p : ctx.parametar()) out.add((Param) visit(p));
        return out;
    }

    private Set<Modifier> modifiers(List<DarmarParser.ModifikatorContext> list) {
        Set<Modifier> out = EnumSet.noneOf(Modifier.class);
        for (var ctx : list) {
            Modifier m = Modifier.valueOf(ctx.getText().toUpperCase());
            if (!out.add(m)) throw error(ctx.start, "ponovljen modifikator " + ctx.getText());
            if (out.contains(Modifier.PUBLIC) && out.contains(Modifier.PRIVATE))
                throw error(ctx.start, "public i private ne mogu zajedno");
        }
        return out;
    }

    private TypeNode typeNode(Token t) {
        return new TypeNode(line(t), col(t), t.getText());
    }

    private Name name(Token t) {
        return new Name(line(t), col(t), t.getText());
    }

    // deklaracije

    @Override public Node visitProgram(DarmarParser.ProgramContext ctx) {
        List<ClassDecl> classes = new ArrayList<>();
        for (var k : ctx.klasa()) classes.add((ClassDecl) visit(k));
        return new Program(line(ctx.start), col(ctx.start), file, classes);
    }

    @Override public Node visitKlasa(DarmarParser.KlasaContext ctx) {
        Token name = ctx.IDENT(0).getSymbol();
        String superName = ctx.EXTENDS() == null ? null : ctx.IDENT(1).getText();
        currentClass = name.getText();

        List<FieldDecl> fields = new ArrayList<>();
        List<ConstructorDecl> constructors = new ArrayList<>();   // semantika dodaje podrazumevani
        List<MethodDecl> methods = new ArrayList<>();
        for (var c : ctx.clan()) {
            Node n = visit(c);
            if (n instanceof FieldDecl f) fields.add(f);
            else if (n instanceof ConstructorDecl k) constructors.add(k);
            else methods.add((MethodDecl) n);
        }
        return new ClassDecl(line(name), col(name), name.getText(), superName, fields, constructors, methods);
    }

    @Override public Node visitPolje(DarmarParser.PoljeContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        return new FieldDecl(line(name), col(name), modifiers(ctx.modifikator()),
                (TypeNode) visit(ctx.tip()), name.getText(), expr(ctx.izraz()));
    }

    @Override public Node visitKonstruktor(DarmarParser.KonstruktorContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        if (!name.getText().equals(currentClass))
            throw error(name, "metoda " + name.getText() + " nema povratni tip");
        Set<Modifier> mods = modifiers(ctx.modifikator());
        if (mods.contains(Modifier.STATIC)) throw error(name, "konstruktor ne moze biti static");

        // super(...) na pocetku ide u superCall, na drugom mestu ga odbija semantika
        Block body = (Block) visit(ctx.blok());
        SuperCtorCall superCall = null;
        if (!body.stmts.isEmpty() && body.stmts.get(0) instanceof SuperCtorCall s) {
            superCall = s;
            body.stmts.remove(0);
        }
        return new ConstructorDecl(line(name), col(name), mods, name.getText(),
                params(ctx.parametri()), superCall, body, false);
    }

    @Override public Node visitMetoda(DarmarParser.MetodaContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        TypeNode type = ctx.VOID() != null ? typeNode(ctx.VOID().getSymbol()) : (TypeNode) visit(ctx.tip());
        return new MethodDecl(line(name), col(name), modifiers(ctx.modifikator()), type,
                name.getText(), params(ctx.parametri()), (Block) visit(ctx.blok()));
    }

    @Override public Node visitMain(DarmarParser.MainContext ctx) {
        Token name = ctx.IDENT(0).getSymbol();
        Token type = ctx.IDENT(1).getSymbol();
        Token arg = ctx.IDENT(2).getSymbol();
        if (!name.getText().equals("main") || !type.getText().equals("String"))
            throw error(type, "niz je dozvoljen samo u main(String[] args)");
        Set<Modifier> mods = modifiers(ctx.modifikator());
        if (!mods.equals(EnumSet.of(Modifier.PUBLIC, Modifier.STATIC)))
            throw error(name, "main mora biti public static");

        // generator prepoznaje main po tipu "String[]"
        Param param = new Param(line(arg), col(arg), new TypeNode(line(type), col(type), "String[]"), arg.getText());
        return new MethodDecl(line(name), col(name), mods, typeNode(ctx.VOID().getSymbol()),
                name.getText(), List.of(param), (Block) visit(ctx.blok()));
    }

    @Override public Node visitParametar(DarmarParser.ParametarContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        return new Param(line(name), col(name), (TypeNode) visit(ctx.tip()), name.getText());
    }

    @Override public Node visitTip(DarmarParser.TipContext ctx) {
        return typeNode(ctx.start);
    }

    // naredbe

    @Override public Node visitBlok(DarmarParser.BlokContext ctx) {
        List<Stmt> stmts = new ArrayList<>();
        for (var n : ctx.naredba()) stmts.add(stmt(n));
        return new Block(line(ctx.start), col(ctx.start), stmts);
    }

    // Java ne dozvoljava deklaraciju kao telo if, while i for
    private Stmt body(DarmarParser.NaredbaContext ctx) {
        if (ctx instanceof DarmarParser.DeklaracijaContext)
            throw error(ctx.start, "deklaracija mora biti u bloku");
        return stmt(ctx);
    }

    private VarDeclStmt varDecl(DarmarParser.TipContext type, TerminalNode ident, DarmarParser.IzrazContext init) {
        Token name = ident.getSymbol();
        return new VarDeclStmt(line(name), col(name), (TypeNode) visit(type), name.getText(), expr(init));
    }

    @Override public Node visitDeklaracija(DarmarParser.DeklaracijaContext ctx) {
        return varDecl(ctx.tip(), ctx.IDENT(), ctx.izraz());
    }

    @Override public Node visitProstaNaredba(DarmarParser.ProstaNaredbaContext ctx) {
        return visit(ctx.prosta());
    }

    @Override public Node visitIf(DarmarParser.IfContext ctx) {
        return new IfStmt(line(ctx.start), col(ctx.start), expr(ctx.izraz()),
                body(ctx.naredba(0)), body(ctx.naredba(1)));
    }

    @Override public Node visitWhile(DarmarParser.WhileContext ctx) {
        return new WhileStmt(line(ctx.start), col(ctx.start), expr(ctx.izraz()), body(ctx.naredba()));
    }

    @Override public Node visitFor(DarmarParser.ForContext ctx) {
        return new ForStmt(line(ctx.start), col(ctx.start), stmt(ctx.forInit()), expr(ctx.izraz()),
                stmt(ctx.prosta()), body(ctx.naredba()));
    }

    @Override public Node visitForInit(DarmarParser.ForInitContext ctx) {
        if (ctx.prosta() != null) return visit(ctx.prosta());
        return varDecl(ctx.tip(), ctx.IDENT(), ctx.izraz());
    }

    @Override public Node visitBreak(DarmarParser.BreakContext ctx) {
        return new BreakStmt(line(ctx.start), col(ctx.start));
    }

    @Override public Node visitContinue(DarmarParser.ContinueContext ctx) {
        return new ContinueStmt(line(ctx.start), col(ctx.start));
    }

    @Override public Node visitReturn(DarmarParser.ReturnContext ctx) {
        return new ReturnStmt(line(ctx.start), col(ctx.start), expr(ctx.izraz()));
    }

    @Override public Node visitSuperKonstruktor(DarmarParser.SuperKonstruktorContext ctx) {
        return new SuperCtorCall(line(ctx.start), col(ctx.start), args(ctx.argumenti()));
    }

    @Override public Node visitDodela(DarmarParser.DodelaContext ctx) {
        return new AssignStmt(line(ctx.start), col(ctx.start), expr(ctx.cilj()), ctx.op.getText(), expr(ctx.izraz()));
    }

    @Override public Node visitIncDec(DarmarParser.IncDecContext ctx) {
        return new IncDecStmt(line(ctx.start), col(ctx.start), expr(ctx.cilj()), ctx.op.getText());
    }

    @Override public Node visitNewNaredba(DarmarParser.NewNaredbaContext ctx) {
        return new ExprStmt(line(ctx.start), col(ctx.start),
                newExpr(ctx.start, ctx.IDENT(), ctx.argumenti()));
    }

    @Override public Node visitPozivNaredba(DarmarParser.PozivNaredbaContext ctx) {
        // (f()); nije naredba u Javi, a u AST-u se zagrade vise ne vide
        var p = ctx.poziv().postfiks();
        boolean parens = p.getChildCount() == 1 && p.primarni() instanceof DarmarParser.ZagradeContext;
        Expr e = expr(p);
        if (parens || !(e instanceof MethodCall)) throw error(ctx.start, "izraz nije naredba");
        return new ExprStmt(line(ctx.start), col(ctx.start), e);
    }

    @Override public Node visitCilj(DarmarParser.CiljContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        if (ctx.postfiks() == null) return name(name);
        return new FieldAccess(line(name), col(name), expr(ctx.postfiks()), name.getText());
    }

    // izrazi

    @Override public Node visitUnarni(DarmarParser.UnarniContext ctx) {
        // 2147483648 sme samo odmah iza minusa, bez zagrada
        if (ctx.op.getType() == DarmarParser.MINUS && ctx.izraz().getText().equals("2147483648"))
            return new IntLit(line(ctx.op), col(ctx.op), Integer.MIN_VALUE);
        return new Unary(line(ctx.op), col(ctx.op), ctx.op.getText(), expr(ctx.izraz()));
    }

    @Override public Node visitKast(DarmarParser.KastContext ctx) {
        return new Cast(line(ctx.start), col(ctx.start), typeNode(ctx.uTip), expr(ctx.izraz()));
    }

    @Override public Node visitBinarni(DarmarParser.BinarniContext ctx) {
        return new Binary(line(ctx.op), col(ctx.op), ctx.op.getText(), expr(ctx.izraz(0)), expr(ctx.izraz(1)));
    }

    // a.b().c ide sleva nadesno, svaki deo je cilj sledeceg
    @Override public Node visitPostfiks(DarmarParser.PostfiksContext ctx) {
        Expr e = expr(ctx.primarni());
        int i = 1;
        while (i < ctx.getChildCount()) {
            Token name = ((TerminalNode) ctx.getChild(i + 1)).getSymbol();
            i += 2;                                      // . IDENT
            if (i < ctx.getChildCount() && ctx.getChild(i).getText().equals("(")) {
                var a = ctx.getChild(i + 1) instanceof DarmarParser.ArgumentiContext x ? x : null;
                e = new MethodCall(line(name), col(name), e, false, name.getText(), args(a));
                i += a == null ? 2 : 3;                  // ( argumenti? )
            } else {
                e = new FieldAccess(line(name), col(name), e, name.getText());
            }
        }
        return e;
    }

    @Override public Node visitIntLiteral(DarmarParser.IntLiteralContext ctx) {
        try {
            return new IntLit(line(ctx.start), col(ctx.start), Integer.parseInt(ctx.getText()));
        } catch (NumberFormatException e) {
            throw error(ctx.start, "ceo broj " + ctx.getText() + " je van opsega tipa int");
        }
    }

    @Override public Node visitDoubleLiteral(DarmarParser.DoubleLiteralContext ctx) {
        double value = Double.parseDouble(ctx.getText());
        // Java odbija i broj koji se zaokruzi na 0
        if (Double.isInfinite(value) || value == 0 && ctx.getText().matches(".*[1-9].*"))
            throw error(ctx.start, "decimalni broj je van opsega tipa double");
        return new DoubleLit(line(ctx.start), col(ctx.start), value);
    }

    @Override public Node visitStringLiteral(DarmarParser.StringLiteralContext ctx) {
        String text = ctx.getText();
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i < text.length() - 1; i++) {    // bez navodnika
            char c = text.charAt(i);
            if (c == '\\') {
                c = text.charAt(++i);
                if (c == 'n') c = '\n';
                else if (c == 't') c = '\t';
            }
            sb.append(c);
        }
        return new StringLit(line(ctx.start), col(ctx.start), sb.toString());
    }

    @Override public Node visitBoolLiteral(DarmarParser.BoolLiteralContext ctx) {
        return new BoolLit(line(ctx.start), col(ctx.start), ctx.TRUE() != null);
    }

    @Override public Node visitNullLiteral(DarmarParser.NullLiteralContext ctx) {
        return new NullLit(line(ctx.start), col(ctx.start));
    }

    @Override public Node visitThis(DarmarParser.ThisContext ctx) {
        return new ThisExpr(line(ctx.start), col(ctx.start));
    }

    @Override public Node visitIme(DarmarParser.ImeContext ctx) {
        return name(ctx.start);
    }

    @Override public Node visitPozivMetode(DarmarParser.PozivMetodeContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        return new MethodCall(line(name), col(name), null, false, name.getText(), args(ctx.argumenti()));
    }

    @Override public Node visitSuperPoziv(DarmarParser.SuperPozivContext ctx) {
        Token name = ctx.IDENT().getSymbol();
        return new MethodCall(line(name), col(name), null, true, name.getText(), args(ctx.argumenti()));
    }

    @Override public Node visitNew(DarmarParser.NewContext ctx) {
        return newExpr(ctx.start, ctx.IDENT(), ctx.argumenti());
    }

    private NewExpr newExpr(Token start, TerminalNode cls, DarmarParser.ArgumentiContext a) {
        return new NewExpr(line(start), col(start), cls.getText(), args(a));
    }

    @Override public Node visitZagrade(DarmarParser.ZagradeContext ctx) {
        Node e = visit(ctx.izraz());
        if (e instanceof Name n) n.inParens = true;
        return e;
    }
}
