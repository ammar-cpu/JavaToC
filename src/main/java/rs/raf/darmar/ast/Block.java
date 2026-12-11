package rs.raf.darmar.ast;

import java.util.List;

public class Block extends Stmt {
    public final List<Stmt> stmts;

    public Block(int line, int column, List<Stmt> stmts) {
        super(line, column);
        this.stmts = stmts;
    }

    @Override public <R> R accept(AstVisitor<R> v) { return v.visit(this); }
}
