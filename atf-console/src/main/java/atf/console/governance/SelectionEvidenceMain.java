package atf.console.governance;

import atf.governance.reports.SelectionEvidenceCli;
import java.io.IOException;

/** Binds the evidence commands to the native process. */
public final class SelectionEvidenceMain {
    private SelectionEvidenceMain() { }

    public static void main(String[] args) throws IOException {
        int status = SelectionEvidenceCli.run(args, System.out);
        if (status != 0) System.exit(status);
    }
}
