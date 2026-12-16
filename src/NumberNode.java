import java.math.BigDecimal;
import java.util.Set;

public final class NumberNode implements ExpressionNode {
    private final BigDecimal value;

    public NumberNode(BigDecimal value) {
        this.value = value;
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        return value;
    }

    @Override
    public void collectReferences(Set<CellAddress> references) { }
}
