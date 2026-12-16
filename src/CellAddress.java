
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CellAddress implements Comparable<CellAddress> {
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("([A-Za-z]+)([1-9][0-9]*)");

    private final int column;
    private final int row;

    public CellAddress(int column, int row) {
        if (column < 1 || row < 1) {
            throw new IllegalArgumentException("Row and column must be positive integers.");
        }
        this.column = column;
        this.row = row;
    }

    public static CellAddress parse(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Cell address cannot be null.");
        }
        Matcher matcher = ADDRESS_PATTERN.matcher(input.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Invalid cell address: " + input + " (example: A1).");
        }

        String letters = matcher.group(1).toUpperCase(java.util.Locale.ROOT);
        long columnNumber = 0;
        for (int i = 0; i < letters.length(); i++) {
            columnNumber = columnNumber * 26 + (letters.charAt(i) - 'A' + 1);
            if (columnNumber > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Column number is too large: " + input);
            }
        }

        try {
            return new CellAddress((int) columnNumber, Integer.parseInt(matcher.group(2)));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Row number is too large: " + input, exception);
        }
    }

    public int getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    @Override
    public int compareTo(CellAddress other) {
        int byRow = Integer.compare(this.row, other.row);
        return byRow != 0 ? byRow : Integer.compare(this.column, other.column);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof CellAddress)) return false;
        CellAddress that = (CellAddress) other;
        return column == that.column && row == that.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, row);
    }

    @Override
    public String toString() {
        int remaining = column;
        StringBuilder letters = new StringBuilder();
        while (remaining > 0) {
            remaining--;
            letters.append((char) ('A' + remaining % 26));
            remaining /= 26;
        }
        return letters.reverse().append(row).toString();
    }
}
