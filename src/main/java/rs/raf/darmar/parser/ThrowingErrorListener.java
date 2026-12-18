package rs.raf.darmar.parser;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import rs.raf.darmar.error.CompileError;

// Prva leksicka ili sintaksna greska prekida prevodjenje
public class ThrowingErrorListener extends BaseErrorListener {
    private final String file;

    public ThrowingErrorListener(String file) {
        this.file = file;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg, RecognitionException e) {
        throw new CompileError(file, line, charPositionInLine + 1, msg);
    }
}
