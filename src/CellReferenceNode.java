import java.math.BigDecimal;
import java.util.Set;

public final class CellReferenceNode implements ExpressionNode {
    private final CellAddress reference;

    public CellReferenceNode(CellAddress reference) {
        this.reference = reference;
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        return context.getNumber(reference);
    }

    @Override
    public void collectReferences(Set<CellAddress> references) {
        references.add(reference);
    }
}
