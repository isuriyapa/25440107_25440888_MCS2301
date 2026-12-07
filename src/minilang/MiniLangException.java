package minilang;

/** Base class for MiniLang errors. getMessage() is the one line to print. */
public class MiniLangException extends RuntimeException {
    public MiniLangException(String message) { super(message); }

    /** PARSE ERROR at line:col: expected token */
    public static MiniLangException parse(int line, int col, String expected) {
        return new MiniLangException("PARSE ERROR at " + line + ":" + col + ": expected " + expected);
    }

    /** TYPE ERROR: message */
    public static MiniLangException type(String message) {
        return new MiniLangException("TYPE ERROR: " + message);
    }

    /** RUNTIME ERROR: message */
    public static MiniLangException runtime(String message) {
        return new MiniLangException("RUNTIME ERROR: " + message);
    }
}