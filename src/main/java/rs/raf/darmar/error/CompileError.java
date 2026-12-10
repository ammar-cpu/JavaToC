package rs.raf.darmar.error;

// Greska sa pozicijom, ispis u gcc formatu: Ulaz.java:12:5: greska: ...
public class CompileError extends RuntimeException {
    public final String file;
    public final int line, column;

    public CompileError(String file, int line, int column, String message) {
        super(message);
        this.file = file;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return file + ":" + line + ":" + column + ": greska: " + getMessage();
    }
}
