
import java.util.Objects;

public final class TextContent implements CellContent {
    private final String text;

    public TextContent(String text) {
        this.text = Objects.requireNonNull(text, "Text Cannot be Null.");
    }

    @Override
    public ContentType getType() {
        return ContentType.TEXT;
    }

    @Override
    public String getText() {
        return text;
    }
}
