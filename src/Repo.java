import java.io.IOException;
import java.nio.file.Path;

public final class Repo {
    private final S2VSpreadsheetRepository repository = new S2VSpreadsheetRepository();

    public Spreadsheet load(Path path) throws IOException {
        return repository.load(path);
    }

    public void save(Spreadsheet spreadsheet, Path path) throws IOException {
        repository.save(spreadsheet, path);
    }
}
