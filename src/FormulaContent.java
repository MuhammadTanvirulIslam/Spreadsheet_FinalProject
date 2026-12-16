
public final class FormulaContent implements CellContent {
    private final String formula;

    public FormulaContent(String formula) {
        if (formula == null || !formula.startsWith("=")) {
            throw new IllegalArgumentException("Error! Formula needs to start with '='.");
        }
        this.formula = formula;
    }

    @Override
    public ContentType getType() {
        return ContentType.FORMULA;
    }

    @Override
    public String getText() {
        return formula;
    }
}
