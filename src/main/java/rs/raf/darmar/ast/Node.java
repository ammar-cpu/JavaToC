package rs.raf.darmar.ast;

public abstract class Node {
    /** Pozicija u izvornom fajlu, za poruke CompileError-a (kolona pocinje od 1). */
    public final int line, column;

    protected Node(int line, int column) {
        this.line = line;
        this.column = column;
    }

    public abstract <R> R accept(AstVisitor<R> v);
}
