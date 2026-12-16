import java.math.BigDecimal;
import java.util.Set;

public interface ExpressionNode {
    BigDecimal evaluate(EvaluationContext context);
    void collectReferences(Set<CellAddress> references);
}
