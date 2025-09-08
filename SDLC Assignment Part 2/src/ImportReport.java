import java.util.ArrayList;
import java.util.List;

/**
 * The purpose of this class is to track the results of a file import into
 * various points of data. It checks how many lines were added, how many were skipped,
 * and gives a reason as to why a line was skipped, if it occurred.
 */

public class ImportReport {
    public int added = 0;
    public int skipped = 0;
    public final List<String> errors = new ArrayList<>();

    public String toSummaryString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Imported ").append(added).append(" patron(s); ")
                .append(skipped).append(" line(s) skipped.");
        if (!errors.isEmpty()) {
            sb.append(System.lineSeparator()).append("Details:");
            for (String e : errors) {
                sb.append(System.lineSeparator()).append(" - ").append(e);
            }
        }
        return sb.toString();
    }
}