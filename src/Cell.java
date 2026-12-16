import java.util.Objects;

public final class Cell {
    private final CellAddress address;
    private final CellContent content;

    public Cell(CellAddress address, CellContent content) {
        this.address = Objects.requireNonNull(address, "Cell address cannot be null.");
        this.content = Objects.requireNonNull(content, "Cell content cannot be null.");
    }

    public CellAddress getAddress() {
        return address;
    }

    public CellContent getContent() {
        return content;
    }
}
