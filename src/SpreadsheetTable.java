import java.util.ArrayList;
import java.util.List;

public final class SpreadsheetTable {
    private static final int MAX_ROWS = 30;
    private static final int MAX_COLUMNS = 15;
    private static final int MAX_WIDTH = 22;

    private SpreadsheetTable() { }

    public static String render(Spreadsheet sheet, CellAddress topLeft,
                                CellAddress bottomRight, boolean showComputedValues) {
        if (topLeft.getColumn() > bottomRight.getColumn()
                || topLeft.getRow() > bottomRight.getRow()) {
            throw new SpreadsheetException("First address must be the top-left cell.");
        }
        int columns = bottomRight.getColumn() - topLeft.getColumn() + 1;
        int rows = bottomRight.getRow() - topLeft.getRow() + 1;
        if (columns > MAX_COLUMNS || rows > MAX_ROWS) {
            throw new SpreadsheetException("Table view supports up to " + MAX_ROWS
                    + " rows and " + MAX_COLUMNS + " columns per view.");
        }
        List<List<String>> values = new ArrayList<>();
        int[] widths = new int[columns];
        int rowLabelWidth = Math.max(3, Integer.toString(bottomRight.getRow()).length());
        for (int c = 0; c < columns; c++) {
            String heading = columnLabel(topLeft.getColumn() + c);
            widths[c] = Math.max(4, heading.length());
        }
        for (int row = topLeft.getRow(); row <= bottomRight.getRow(); row++) {
            List<String> line = new ArrayList<>();
            for (int col = topLeft.getColumn(); col <= bottomRight.getColumn(); col++) {
                String address = new CellAddress(col, row).toString();
                String value;
                if (showComputedValues) {
                    try { value = sheet.getTextualValue(address); }
                    catch (SpreadsheetException exception) { value = "#ERROR"; }
                } else {
                    value = sheet.viewContent(address);
                }
                value = shorten(value, MAX_WIDTH);
                line.add(value);
                widths[col - topLeft.getColumn()] = Math.max(widths[col - topLeft.getColumn()], value.length());
            }
            values.add(line);
        }
        StringBuilder out = new StringBuilder();
        appendPadded(out, "", rowLabelWidth);
        out.append(" | ");
        for (int c = 0; c < columns; c++) {
            String heading = columnLabel(topLeft.getColumn() + c);
            appendPadded(out, heading, widths[c]);
            out.append(" | ");
        }
        out.append('\n');
        for (int i = 0; i < rowLabelWidth; i++) out.append('-');
        out.append("-+-");
        for (int width : widths) {
            for (int i = 0; i < width; i++) out.append('-');
            out.append("-+-");
        }
        out.append('\n');
        for (int r = 0; r < rows; r++) {
            appendPadded(out, Integer.toString(topLeft.getRow() + r), rowLabelWidth);
            out.append(" | ");
            for (int c = 0; c < columns; c++) {
                appendPadded(out, values.get(r).get(c), widths[c]);
                out.append(" | ");
            }
            out.append('\n');
        }
        return out.toString();
    }

    private static String columnLabel(int column) {
        String address = new CellAddress(column, 1).toString();
        return address.substring(0, address.length() - 1);
    }

    private static String shorten(String text, int limit) {
        return text.length() <= limit ? text : text.substring(0, limit - 3) + "...";
    }

    private static void appendPadded(StringBuilder output, String text, int width) {
        output.append(text);
        for (int i = text.length(); i < width; i++) output.append(' ');
    }
}
