package atf.governance.packages;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Exact package membership reviews; thresholds and ownership explanations are supplied by the consumer. */
public final class PackageCohesionRules {
    public enum Kind { UNREVIEWED, STALE }

    private PackageCohesionRules() { }

    public static List<Finding> check(Map<String, ? extends Collection<String>> inventory, int limit,
                                      Map<String, Review> reviewed) {
        if (limit < 1) throw new IllegalArgumentException("GOV-SOURCE-CONFIG: positive package limit required");
        Objects.requireNonNull(inventory, "package inventory");
        Objects.requireNonNull(reviewed, "package reviews");
        var result = new ArrayList<Finding>();
        inventory.forEach((key, files) -> {
            if (files.size() <= limit) return;
            Review review = reviewed.get(key);
            var declared = review == null ? new HashSet<String>() : new HashSet<>(review.files());
            if (review == null || review.files().size() != declared.size() || files.size() != declared.size()
                    || !declared.containsAll(files) || review.reason().isBlank() || review.action().isBlank()) {
                result.add(new Finding(Kind.UNREVIEWED, key, List.copyOf(files)));
            }
        });
        reviewed.keySet().stream().sorted().forEach(key -> {
            Collection<String> files = inventory.get(key);
            if (files == null || files.size() <= limit) result.add(new Finding(Kind.STALE, key, List.of()));
        });
        return List.copyOf(result);
    }

    public record Review(List<String> files, String reason, String action) {
        public Review { files = List.copyOf(files); Objects.requireNonNull(reason); Objects.requireNonNull(action); }
    }

    public record Finding(Kind kind, String scope, List<String> files) {
        public Finding { files = List.copyOf(files); }
    }
}
