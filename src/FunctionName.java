import java.util.Locale;

public enum FunctionName {
    SUM, MIN, MAX, AVERAGE;

    public static FunctionName fromText(String text) {
        try {
            return valueOf(text.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new SpreadsheetException("Unknown function: " + text);
        }
    }
}
