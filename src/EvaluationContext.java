import java.math.BigDecimal;

public interface EvaluationContext {
    BigDecimal getNumber(CellAddress address);
}
