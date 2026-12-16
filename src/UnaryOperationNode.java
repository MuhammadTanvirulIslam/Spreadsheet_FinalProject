import java.math.BigDecimal;
import java.util.Set;

public final class UnaryOperationNode implements ExpressionNode {
    private final char operator;
    private final ExpressionNode operand;

    public UnaryOperationNode(char operator, ExpressionNode operand) {
        this.operator = operator;
        this.operand = operand;
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        BigDecimal value = operand.evaluate(context);
        return operator == '-' ? value.negate() : value;
    }

    @Override
    public void collectReferences(Set<CellAddress> references) {
        operand.collectReferences(references);
    }
}
