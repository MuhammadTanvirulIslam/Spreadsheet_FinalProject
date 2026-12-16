import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class CellRange {
    public static final long MAX_REFERENCES = 100_000;
    private final CellAddress start;
    private final CellAddress end;

    public CellRange(CellAddress start, CellAddress end) {
        this.start = Objects.requireNonNull(start);
        this.end = Objects.requireNonNull(end);
        if (start.getColumn() > end.getColumn() || start.getRow() > end.getRow()) {
            throw new SpreadsheetException("Invalid range " + start + ":" + end
                    + ": first address must be top-left.");
        }
        long width = (long) end.getColumn() - start.getColumn() + 1;
        long height = (long) end.getRow() - start.getRow() + 1;
        if (width * height > MAX_REFERENCES) {
            throw new SpreadsheetException("Range " + start + ":" + end
                    + " is too large (maximum " + MAX_REFERENCES + " cells).");
        }
    }

    public CellAddress getStart() { return start; }
    public CellAddress getEnd() { return end; }

    public List<CellAddress> getCells() {
        List<CellAddress> result = new ArrayList<>();
        for (long row = start.getRow(); row <= end.getRow(); row++) {
            for (long column = start.getColumn(); column <= end.getColumn(); column++) {
                result.add(new CellAddress((int) column, (int) row));
            }
        }
        return result;
    }
}
