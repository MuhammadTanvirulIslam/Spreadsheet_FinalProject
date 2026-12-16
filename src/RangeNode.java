import java.math.BigDecimal;
import java.util.Set;

public final class RangeNode implements ExpressionNode {
    private final CellRange range;

    public RangeNode(CellRange range) {
        this.range = range;
    }

    public CellRange getRange() {
        return range;
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        throw new SpreadsheetException("Ranges can only be used as function arguments.");
    }

    @Override
    public void collectReferences(Set<CellAddress> references) {
        references.addAll(range.getCells());
    }
}
