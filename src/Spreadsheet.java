import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Spreadsheet {
    private final Map<CellAddress, Cell> cells = new HashMap<>();
    private final FormulaEngine engine = new FormulaEngine(this, new ShuntingYardParser());

    public void setContent(CellAddress address, CellContent content) {
        Objects.requireNonNull(address, "Cell address cannot be null.");
        Objects.requireNonNull(content, "Cell content cannot be null.");
        engine.onCellChanged(address, content);
    }

    void replaceCellInternal(CellAddress address, CellContent content) {
        if (content.getText().isEmpty()) cells.remove(address);
        else cells.put(address, new Cell(address, content));
    }

    public void setNumber(String address, String value) {
        setContent(CellAddress.parse(address), new NumberContent(value));
    }

    public void setText(String address, String value) {
        setContent(CellAddress.parse(address), new TextContent(value));
    }

    public void setFormula(String address, String formula) {
        setContent(CellAddress.parse(address), new FormulaContent(formula));
    }

    public void clearCell(String address) {
        setContent(CellAddress.parse(address), new TextContent(""));
    }

    public Optional<CellContent> getContent(CellAddress address) {
        Objects.requireNonNull(address, "Cell address cannot be null.");
        Cell cell = cells.get(address);
        return cell == null ? Optional.empty() : Optional.of(cell.getContent());
    }

    public Optional<CellContent> getContent(String address) {
        return getContent(CellAddress.parse(address));
    }

    public String viewContent(String address) {
        return getContent(address).map(CellContent::getText).orElse("");
    }

    public BigDecimal getNumericValue(String address) {
        return getNumericValue(CellAddress.parse(address));
    }

    public BigDecimal getNumericValue(CellAddress address) {
        return engine.getNumericValue(address);
    }

    public String getTextualValue(String address) {
        CellAddress addr = CellAddress.parse(address);
        CellContent content = getContent(addr).orElse(null);
        if (content == null) return "";
        if (content.getType() != ContentType.FORMULA) return content.getText();
        return formatNumber(engine.getNumericValue(addr));
    }

    public static String formatNumber(BigDecimal value) {
        if (value.signum() == 0) return "0";
        return value.stripTrailingZeros().toPlainString();
    }

    public List<Cell> getCells() {
        List<Cell> result = new ArrayList<>(cells.values());
        result.sort(Comparator.comparing(Cell::getAddress));
        return Collections.unmodifiableList(result);
    }

    public int size() { return cells.size(); }
}
