import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.NavigableMap;
import java.util.TreeMap;

public final class S2VSpreadsheetRepository {

    public Spreadsheet load(Path path) throws IOException {
        Spreadsheet loaded = new Spreadsheet();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int row = 0;
            while ((line = reader.readLine()) != null) {
                row++;
                String[] fields = line.split(";", -1);
                for (int column = 0; column < fields.length; column++) {
                    String field = fields[column];
                    if (field.isEmpty()) continue;
                    CellAddress address = new CellAddress(column + 1, row);
                    CellContent content;
                    if (field.startsWith("=")) {
                        content = new FormulaContent(field.replace(',', ';'));
                    } else if (isNumber(field)) {
                        content = new NumberContent(field);
                    } else {
                        content = new TextContent(field);
                    }
                    try {
                        loaded.setContent(address, content);
                    } catch (IllegalArgumentException exception) {
                        throw new IOException("Invalid cell " + address + " at file line " + row
                                + ": " + exception.getMessage(), exception);
                    }
                }
            }
        }
        return loaded;
    }

    public void save(Spreadsheet spreadsheet, Path path) throws IOException {
        if (spreadsheet == null || path == null) {
            throw new IllegalArgumentException("Spreadsheet and output path cannot be null.");
        }
        NavigableMap<Integer, NavigableMap<Integer, CellContent>> byRow = new TreeMap<>();
        for (Cell cell : spreadsheet.getCells()) {
            validateCanSave(cell);
            byRow.computeIfAbsent(cell.getAddress().getRow(), ignored -> new TreeMap<>())
                    .put(cell.getAddress().getColumn(), cell.getContent());
        }

        Path absolute = path.toAbsolutePath();
        Path parent = absolute.getParent();
        Path temporary = Files.createTempFile(parent, ".spreadsheet-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                int lastRow = byRow.isEmpty() ? 0 : byRow.lastKey();
                for (int row = 1; row <= lastRow; row++) {
                    NavigableMap<Integer, CellContent> rowCells = byRow.get(row);
                    if (rowCells != null) {
                        int lastCol = rowCells.lastKey();
                        for (int col = 1; col <= lastCol; col++) {
                            if (col > 1) writer.write(';');
                            CellContent content = rowCells.get(col);
                            if (content != null) {
                                String raw = content.getText();
                                writer.write(content.getType() == ContentType.FORMULA
                                        ? raw.replace(';', ',') : raw);
                            }
                        }
                    }
                    writer.newLine();
                }
            }
            try {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static boolean isNumber(String text) {
        try {
            new java.math.BigDecimal(text);
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private static void validateCanSave(Cell cell) throws IOException {
        String text = cell.getContent().getText();
        if (text.contains("\n") || text.contains("\r")) {
            throw new IOException("Cell " + cell.getAddress() + ": S2V cannot store newlines.");
        }
        if (cell.getContent().getType() == ContentType.TEXT && text.contains(";")) {
            throw new IOException("Cell " + cell.getAddress() + ": S2V cannot store ';' in plain text.");
        }
    }
}
