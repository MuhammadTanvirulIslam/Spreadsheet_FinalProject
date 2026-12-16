import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class FunctionCallNode implements ExpressionNode {
    private final FunctionName name;
    private final List<ExpressionNode> arguments;

    public FunctionCallNode(FunctionName name, List<ExpressionNode> arguments) {
        if (arguments == null || arguments.isEmpty()) {
            throw new SpreadsheetException("Function " + name + " needs at least one argument.");
        }
        this.name = name;
        this.arguments = Collections.unmodifiableList(new ArrayList<>(arguments));
    }

    @Override
    public BigDecimal evaluate(EvaluationContext context) {
        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal minimum = null;
        BigDecimal maximum = null;
        long count = 0;
        for (ExpressionNode argument : arguments) {
            if (argument instanceof RangeNode) {
                RangeNode rangeArgument = (RangeNode) argument;
                for (CellAddress cell : rangeArgument.getRange().getCells()) {
                    BigDecimal value = context.getNumber(cell);
                    sum = sum.add(value);
                    minimum = minimum == null ? value : minimum.min(value);
                    maximum = maximum == null ? value : maximum.max(value);
                    count++;
                }
            } else {
                BigDecimal value = argument.evaluate(context);
                sum = sum.add(value);
                minimum = minimum == null ? value : minimum.min(value);
                maximum = maximum == null ? value : maximum.max(value);
                count++;
            }
        }
        switch (name) {
            case SUM: return sum;
            case MIN: return minimum;
            case MAX: return maximum;
            case AVERAGE: return sum.divide(BigDecimal.valueOf(count), MathContext.DECIMAL64);
            default: throw new SpreadsheetException("Unknown function: " + name);
        }
    }

    @Override
    public void collectReferences(Set<CellAddress> references) {
        for (ExpressionNode argument : arguments) {
            argument.collectReferences(references);
        }
    }
}
