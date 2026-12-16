import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Set;

public final class BinaryOperationNode implements ExpressionNode {
    private final char operator;
    private final ExpressionNode left;
    private final ExpressionNode right;

    public BinaryOperationNode(char operator, ExpressionNode left, ExpressionNode right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        BigDecimal a = left.evaluate(context);
        BigDecimal b = right.evaluate(context);
        switch (operator) {
            case '+': return a.add(b);
            case '-': return a.subtract(b);
            case '*': return a.multiply(b);
            case '/':
                if (b.signum() == 0) {
                    throw new SpreadsheetException("Division by zero.");
                }
                return a.divide(b, MathContext.DECIMAL64);
            default: throw new SpreadsheetException("Unknown operator: " + operator);
        }
    }

    @Override
    public void collectReferences(Set<CellAddress> references) {
        left.collectReferences(references);
        right.collectReferences(references);
    }
}
