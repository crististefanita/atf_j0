package atf.governance.reports;

import atf.governance.evidence.CanonicalFiles;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Resolves analyzer locations against one frozen module inventory. No filesystem rediscovery or guessed matches. */
public final class NativeSourceLocations implements NativeAnalyzerReports.SourceResolver {
    private final String root;
    private final Map<String, String> suffixes = new HashMap<>();
    private final Set<String> ambiguous = new HashSet<>();
    private final Set<String> sources;

    public NativeSourceLocations(Path project, Collection<String> files) {
        root = project.toAbsolutePath().normalize().toString().replace('\\', '/');
        sources = Set.copyOf(files);
        if (sources.isEmpty() || sources.size() != files.size())
            throw new IllegalArgumentException("REPORT-PROFILE: supply unique, nonempty source paths");
        for (String file : sources) {
            if (!CanonicalFiles.validRelative(file) || !file.endsWith(".java"))
                throw new IllegalArgumentException("REPORT-PROFILE: expected a project-relative Java path: " + file);
            for (int start = 0; start < file.length();) {
                String suffix = file.substring(start);
                if (suffixes.putIfAbsent(suffix, file) != null) ambiguous.add(suffix);
                int slash = file.indexOf('/', start);
                if (slash < 0) break;
                start = slash + 1;
            }
        }
    }

    @Override public String resolve(String file, String type) throws IOException {
        String path = file.replace('\\', '/');
        String prefix = root.endsWith("/") ? root : root + "/";
        if (path.startsWith(prefix)) path = path.substring(prefix.length());
        if (!path.isEmpty() && !CanonicalFiles.validRelative(path))
            throw unresolved(file, type);
        if (sources.contains(path)) return path;
        String match = unique(path);
        if (match == null && !type.isBlank()) {
            int nested = type.indexOf('$');
            String owner = nested < 0 ? type : type.substring(0, nested);
            match = unique(owner.replace('.', '/') + ".java");
        }
        if (match == null) throw unresolved(file, type);
        return match;
    }

    private String unique(String suffix) {
        return ambiguous.contains(suffix) ? null : suffixes.get(suffix);
    }

    private static NativeXmlReports.InvalidReport unresolved(String file, String type) {
        return new NativeXmlReports.InvalidReport("REPORT-SOURCE-LOCATION",
                "Resolve the native location to exactly one frozen Java source: " + file + " (" + type + ")");
    }
}
