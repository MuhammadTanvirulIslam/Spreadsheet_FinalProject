
import java.math.BigDecimal;

public final class NumberContent implements CellContent {
    private final BigDecimal number;
    private final String originalText;

    public NumberContent(String text) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("Numeric content cannot be empty.");
        }
        try {
            this.number = new BigDecimal(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid number: " + text, exception);
        }
        this.originalText = text;
    }

    public BigDecimal getNumber() {
        return number;
    }

    @Override
    public ContentType getType() {
        return ContentType.NUMBER;
    }

    @Override
    public String getText() {
        return originalText;
    }
}
