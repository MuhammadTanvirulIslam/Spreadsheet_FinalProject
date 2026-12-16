import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Scanner;

public final class Main {
    private static final Repo REPOSITORY = new Repo();
    private static Spreadsheet spreadsheet = new Spreadsheet();

    private Main() { }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = ask(scanner, "Choose an option: ").trim();
                try {
                    switch (choice) {
                        case "1": setCell(scanner); break;
                        case "2": viewCell(scanner); break;
                        case "3": listCells(); break;
                        case "4": saveSpreadsheet(scanner); break;
                        case "5": loadSpreadsheet(scanner); break;
                        case "6": viewNumericValue(scanner); break;
                        case "7": viewTextValue(scanner); break;
                        case "8": viewTable(scanner); break;
                        case "9": createNewSpreadsheet(); break;
                        case "0": running = false; break;
                        default: System.out.println("Unknown option. Please try again.");
                    }
                } catch (IllegalArgumentException | IOException exception) {
                    System.out.println("ERROR: " + exception.getMessage());
                }
            }
            System.out.println("Goodbye.");
        }
    }

    private static void printMenu() {
        System.out.println("\n=== SPREADSHEET PROJECT ===");
        System.out.println("1. Set / update / clear cell content");
        System.out.println("2. View raw cell content");
        System.out.println("3. List populated cells");
        System.out.println("4. Save spreadsheet (.s2v)");
        System.out.println("5. Load spreadsheet (.s2v)");
        System.out.println("6. Get numeric cell value");
        System.out.println("7. Get textual cell value");
        System.out.println("8. Show table (raw or evaluated)");
        System.out.println("9. Create new empty spreadsheet");
        System.out.println("0. Exit");
    }

    private static String ask(Scanner scanner, String question) {
        System.out.print(question);
        return scanner.nextLine();
    }

    private static void setCell(Scanner scanner) {
        String address = ask(scanner, "Cell address (e.g. A1, CB2): ");
        CellAddress.parse(address);
        System.out.println("Type: 1 = number, 2 = text, 3 = formula, 4 = clear");
        String type = ask(scanner, "Choose type: ").trim();
        if (type.equals("4")) {
            spreadsheet.clearCell(address);
            System.out.println("Cell cleared.");
            return;
        }
        if (!type.equals("1") && !type.equals("2") && !type.equals("3")) {
            System.out.println("Invalid content type.");
            return;
        }
        String value = ask(scanner, "Enter cell content (formulas start with '='): ");
        switch (type) {
            case "1": spreadsheet.setNumber(address, value); break;
            case "2": spreadsheet.setText(address, value); break;
            case "3": spreadsheet.setFormula(address, value); break;
            default: throw new IllegalStateException("Unexpected content type");
        }
        System.out.println(value.isEmpty() ? "Cell cleared." : "Cell content updated; dependent values recalculated.");
    }

    private static void viewCell(Scanner scanner) {
        String address = CellAddress.parse(ask(scanner, "Cell address: ")).toString();
        CellContent content = spreadsheet.getContent(address).orElse(null);
        if (content == null) System.out.println(address + " is empty.");
        else System.out.println(address + " [" + content.getType() + "] content: " + content.getText());
    }

    private static void viewNumericValue(Scanner scanner) {
        String address = ask(scanner, "Cell address: ");
        BigDecimal value = spreadsheet.getNumericValue(address);
        System.out.println(CellAddress.parse(address) + " numeric value: " + Spreadsheet.formatNumber(value));
    }

    private static void viewTextValue(Scanner scanner) {
        String address = ask(scanner, "Cell address: ");
        System.out.println(CellAddress.parse(address) + " textual value: " + spreadsheet.getTextualValue(address));
    }

    private static void listCells() {
        List<Cell> cells = spreadsheet.getCells();
        if (cells.isEmpty()) System.out.println("Spreadsheet is empty.");
        for (Cell cell : cells) {
            System.out.println(cell.getAddress() + " [" + cell.getContent().getType()
                    + "] = " + cell.getContent().getText());
        }
    }

    private static void viewTable(Scanner scanner) {
        CellAddress first = CellAddress.parse(ask(scanner, "Top-left (e.g. A1): "));
        CellAddress last = CellAddress.parse(ask(scanner, "Bottom-right (e.g. D5): "));
        boolean evaluated = ask(scanner, "Show 1 = raw content, 2 = evaluated values: ").trim().equals("2");
        System.out.println(SpreadsheetTable.render(spreadsheet, first, last, evaluated));
    }

    private static void saveSpreadsheet(Scanner scanner) throws IOException {
        Path path = Paths.get(ask(scanner, "File path to save (.s2v): ").trim());
        REPOSITORY.save(spreadsheet, path);
        System.out.println("Saved: " + path);
    }

    private static void loadSpreadsheet(Scanner scanner) throws IOException {
        Path path = Paths.get(ask(scanner, "File path to load (.s2v): ").trim());
        Spreadsheet loaded = REPOSITORY.load(path);
        spreadsheet = loaded;
        System.out.println("Loaded " + spreadsheet.size() + " populated cells from " + path);
    }

    private static void createNewSpreadsheet() {
        spreadsheet = new Spreadsheet();
        System.out.println("Created a new, empty spreadsheet.");
    }
}
