package atf.console.governance;

import atf.governance.changes.TestChangeCli;

/** Binds the protected-change commands to the native process. */
public final class TestChangeMain {
    private TestChangeMain() { }

    public static void main(String[] args) {
        int status = TestChangeCli.run(args, System.out, System.err);
        if (status != 0) System.exit(status);
    }
}
