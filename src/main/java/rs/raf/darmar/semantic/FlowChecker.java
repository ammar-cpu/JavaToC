package rs.raf.darmar.semantic;

import rs.raf.darmar.ast.*;
import rs.raf.darmar.error.CompileError;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Nedostizne naredbe i citanje promenljive bez vrednosti, poziva ga TypeChecker za svako telo. */
class FlowChecker {
    private final String file;

    private Set<VarInfo> assigned = new HashSet<>();   // null posle skoka, tu vazi za sve promenljive
    private boolean reachable = true;
    private final Deque<Loop> loops = new ArrayDeque<>();

    // stanja sa kojima se izlazi iz petlje ili ide na sledeci krug
    private static class Loop {
        Set<VarInfo> atBreak, atContinue;              // null dok nema skoka
        boolean hasBreak;
    }

    FlowChecker(String file) {
        this.file = file;
    }

    void check(Block body) { stmt(body); }

    private CompileError error(Node n, String message) {
        return new CompileError(file, n.line, n.column, message);
    }

    // promenljiva ima vrednost samo ako je ima na oba puta
    private static Set<VarInfo> join(Set<VarInfo> a, Set<VarInfo> b) {
        if (a == null) return b;
        if (b == null) return a;
        Set<VarInfo> out = new HashSet<>(a);
        out.retainAll(b);
        return out;
    }

    private void assign(VarInfo v) {
        if (assigned == null) return;
        assigned = new HashSet<>(assigned);            // staro stanje mozda ceka spajanje
        assigned.add(v);
    }

    private void jump() {
        assigned = null;
        reachable = false;
    }

    private void stmt(Stmt s) {
        if (!reachable) throw error(s, "nedostizna naredba");

        if (s instanceof Block b) {
            for (Stmt x : b.stmts) stmt(x);
        } else if (s instanceof VarDeclStmt d) {
            if (d.init != null) {
                expr(d.init);
                assign(d.info);
            }
        } else if (s instanceof AssignStmt a) {
            boolean local = a.target instanceof Name n && n.kind == Name.Kind.LOCAL;
            if (!local || !a.op.equals("=")) expr(a.target);   // += cita staru vrednost
            expr(a.value);
            if (local) assign(((Name) a.target).var);
        } else if (s instanceof IncDecStmt i) {
            expr(i.target);
        } else if (s instanceof ExprStmt e) {
            expr(e.expr);
        } else if (s instanceof ReturnStmt r) {
            if (r.value != null) expr(r.value);
            jump();
        } else if (s instanceof BreakStmt) {
            Loop l = loops.peek();
            l.atBreak = join(l.atBreak, assigned);
            l.hasBreak = true;
            jump();
        } else if (s instanceof ContinueStmt) {
            Loop l = loops.peek();
            l.atContinue = join(l.atContinue, assigned);
            jump();
        } else if (s instanceof IfStmt i) {
            ifStmt(i);
        } else if (s instanceof WhileStmt w) {
            loop(w.cond, null, w.body);
        } else if (s instanceof ForStmt f) {
            if (f.init != null) stmt(f.init);
            loop(f.cond, f.update, f.body);
        }
    }

    // if (false) je u Javi dozvoljen, pa uslov ne utice na dostiznost
    private void ifStmt(IfStmt n) {
        expr(n.cond);
        Object c = constant(n.cond);
        Set<VarInfo> before = assigned;

        assigned = Boolean.FALSE.equals(c) ? null : before;
        stmt(n.thenStmt);
        Set<VarInfo> afterThen = assigned;
        boolean thenEnds = reachable;

        assigned = Boolean.TRUE.equals(c) ? null : before;
        reachable = true;
        if (n.elseStmt != null) stmt(n.elseStmt);
        assigned = join(afterThen, assigned);
        reachable |= thenEnds;
    }

    // cond je null za for bez uslova, update za while
    private void loop(Expr cond, Stmt update, Stmt body) {
        if (cond != null) expr(cond);
        Object c = cond == null ? Boolean.TRUE : constant(cond);
        if (Boolean.FALSE.equals(c)) throw error(body, "nedostizna naredba");
        Set<VarInfo> before = assigned;

        Loop l = new Loop();
        loops.push(l);
        stmt(body);
        loops.pop();

        if (update != null) {
            assigned = join(assigned, l.atContinue);
            reachable = true;
            stmt(update);
        }
        boolean endless = Boolean.TRUE.equals(c);
        assigned = join(endless ? null : before, l.atBreak);
        reachable = !endless || l.hasBreak;
    }

    // vrednost izraza poznata pri prevodjenju (Integer, Double ili Boolean), inace null
    private static Object constant(Expr e) {
        if (e instanceof BoolLit b) return b.value;
        if (e instanceof IntLit i) return i.value;
        if (e instanceof DoubleLit d) return d.value;
        if (e instanceof Unary u) {
            Object v = constant(u.operand);
            if (v instanceof Boolean b) return !b;
            if (v instanceof Integer i) return -i;
            return v instanceof Double d ? -d : null;
        }
        if (e instanceof Cast c) {
            if (!(constant(c.operand) instanceof Number v)) return null;
            if (c.target.resolved == Type.INT) return v.intValue();
            return v.doubleValue();
        }
        if (e instanceof Binary b) {
            Object l = constant(b.left), r = constant(b.right);
            if (l instanceof Boolean x && r instanceof Boolean y) return logic(b.op, x, y);
            if (l instanceof Integer x && r instanceof Integer y && b.type == Type.INT) return arith(b.op, x, y);
            if (l instanceof Number x && r instanceof Number y) return arith(b.op, x.doubleValue(), y.doubleValue());
        }
        return null;
    }

    private static Object logic(String op, boolean x, boolean y) {
        return switch (op) {
            case "&&" -> x && y;
            case "||" -> x || y;
            case "==" -> x == y;
            default -> x != y;
        };
    }

    // deljenje nulom nije konstanta
    private static Object arith(String op, int x, int y) {
        return switch (op) {
            case "+" -> x + y;
            case "-" -> x - y;
            case "*" -> x * y;
            case "/" -> y == 0 ? null : (Object) (x / y);
            default -> y == 0 ? null : (Object) (x % y);
        };
    }

    // i poredjenja celih brojeva, jer svaki int staje u double
    private static Object arith(String op, double x, double y) {
        return switch (op) {
            case "+" -> x + y;
            case "-" -> x - y;
            case "*" -> x * y;
            case "/" -> x / y;
            case "<" -> x < y;
            case "<=" -> x <= y;
            case ">" -> x > y;
            case ">=" -> x >= y;
            case "==" -> x == y;
            default -> x != y;
        };
    }

    private void expr(Expr e) {
        if (e instanceof Name n) {
            if (n.kind == Name.Kind.LOCAL && assigned != null && !assigned.contains(n.var))
                throw error(n, "promenljiva " + n.name + " mozda nema vrednost");
        } else if (e instanceof FieldAccess f) {
            expr(f.target);
        } else if (e instanceof MethodCall m) {
            // System.out nije izraz
            if (m.target != null && m.method != null) expr(m.target);
            exprs(m.args);
        } else if (e instanceof NewExpr n) {
            exprs(n.args);
        } else if (e instanceof Unary u) {
            expr(u.operand);
        } else if (e instanceof Cast c) {
            expr(c.operand);
        } else if (e instanceof Binary b) {
            expr(b.left);
            expr(b.right);
        }
    }

    private void exprs(List<Expr> list) {
        for (Expr e : list) expr(e);
    }
}
