import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


public final class FormulaEngine {
    private final Spreadsheet spreadsheet;
    private final FormulaParser parser;
    private final DependencyGraph dependencyGraph = new DependencyGraph();
    private final Map<CellAddress, ExpressionNode> expressions = new HashMap<>();
    private final Map<CellAddress, BigDecimal> cachedNumbers = new HashMap<>();
    private final Map<CellAddress, SpreadsheetException> cachedErrors = new HashMap<>();
    private final Set<CellAddress> evaluating = new HashSet<>();

    public FormulaEngine(Spreadsheet spreadsheet, FormulaParser parser) {
        this.spreadsheet = spreadsheet;
        this.parser = parser;
    }

    public void onCellChanged(CellAddress address, CellContent content) {
        ExpressionNode parsed = null;
        Set<CellAddress> references = new HashSet<>();
        if (content instanceof FormulaContent) {
            parsed = parser.parse(content.getText());
            parsed.collectReferences(references);
        }
        dependencyGraph.addOrUpdate(address, references);
        spreadsheet.replaceCellInternal(address, content);
        if (parsed == null) expressions.remove(address);
        else expressions.put(address, parsed);

        Set<CellAddress> affected = dependencyGraph.getAffectedCells(address);
        for (CellAddress cell : affected) {
            cachedNumbers.remove(cell);
            cachedErrors.remove(cell);
        }

        for (CellAddress cell : affected) {
            try {
                getNumericValue(cell);
            } catch (SpreadsheetException expected) {
            }
        }
    }

    public BigDecimal getNumericValue(CellAddress address) {
        if (cachedErrors.containsKey(address)) throw cachedErrors.get(address);
        if (cachedNumbers.containsKey(address)) return cachedNumbers.get(address);
        if (!evaluating.add(address)) {
            throw new SpreadsheetException("Circular dependency encountered at " + address + ".");
        }
        try {
            BigDecimal answer = calculate(address);
            cachedNumbers.put(address, answer);
            return answer;
        } catch (SpreadsheetException exception) {
            cachedErrors.put(address, exception);
            throw exception;
        } finally {
            evaluating.remove(address);
        }
    }

    private BigDecimal calculate(CellAddress address) {
        CellContent content = spreadsheet.getContent(address).orElse(null);
        if (content == null) return BigDecimal.ZERO;
        switch (content.getType()) {
            case NUMBER: return ((NumberContent) content).getNumber();
            case TEXT:
                String text = content.getText();
                if (text.isEmpty()) return BigDecimal.ZERO;
                try {
                    return new BigDecimal(text);
                } catch (NumberFormatException exception) {
                    throw new SpreadsheetException("Cell " + address + " contains non-numeric text: '" + text + "'.");
                }
            case FORMULA:
                ExpressionNode node = expressions.get(address);
                if (node == null) throw new SpreadsheetException("Missing parsed formula at " + address + ".");
                return node.evaluate(this::getNumericValue);
            default: throw new SpreadsheetException("Unsupported cell type at " + address + ".");
        }
    }
}
