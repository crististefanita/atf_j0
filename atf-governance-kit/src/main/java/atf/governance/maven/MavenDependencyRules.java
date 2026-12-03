package atf.governance.maven;

import java.util.List;
import java.util.Set;

/** Direct dependency facts only; consumer ownership and required edges are separate policy. */
public final class MavenDependencyRules {
    public static final String ANY = "*";

    /** A reviewed directed replacement is scoped to the exact physical owner publication. */
    public record VersionSubstitution(String ownerCoordinate, String declaredDependency, String selectedDependency) {
        public VersionSubstitution {
            coordinate(ownerCoordinate); coordinate(declaredDependency); coordinate(selectedDependency);
            if (!declaredDependency.substring(0, declaredDependency.lastIndexOf(':'))
                    .equals(selectedDependency.substring(0, selectedDependency.lastIndexOf(':'))))
                throw new IllegalArgumentException("GOV-MAVEN-COMPATIBILITY: replacements must retain dependency group and artifact");
        }
    }

    private MavenDependencyRules() { }

    public static List<MavenProject.Dependency> matching(MavenProject project, String groupId, String artifactId) {
        return matching(project, MavenProject.DependencyRegion.DIRECT, groupId, artifactId);
    }

    public static List<MavenProject.Dependency> matching(MavenProject project, MavenProject.DependencyRegion region,
                                                        String groupId, String artifactId) {
        String group = query(groupId), artifact = query(artifactId);
        return project.dependencies(region).stream().filter(dependency -> (group.equals(ANY) || dependency.groupId().equals(group))
                && (artifact.equals(ANY) || dependency.artifactId().equals(artifact))).toList();
    }

    public static boolean present(MavenProject project, String groupId, String artifactId) {
        return !matching(project, groupId, artifactId).isEmpty();
    }

    public static String effectiveScope(MavenProject.Dependency dependency) {
        return dependency.scope().isBlank() ? "compile" : dependency.scope().strip();
    }

    public static List<MavenProject.Dependency> outsideScope(MavenProject project, String groupId, String artifactId, String scope) {
        String required = query(scope);
        if (required.equals(ANY)) throw new IllegalArgumentException("GOV-MAVEN-SCOPE: an explicit allowed scope is required");
        return matching(project, groupId, artifactId).stream().filter(dependency -> !effectiveScope(dependency).equals(required)).toList();
    }

    /** A missing dependency never satisfies a required scope. */
    public static boolean allHaveScope(MavenProject project, String groupId, String artifactId, String scope) {
        var violations = outsideScope(project, groupId, artifactId, scope);
        return present(project, groupId, artifactId) && violations.isEmpty();
    }

    /** Resolves one local literal property only; no parent, profile, repository or build execution is involved. */
    public static String selectedVersion(MavenProject project, MavenProject.DependencyRegion region, String groupId, String artifactId) {
        var matches = matching(project, region, groupId, artifactId);
        if (matches.isEmpty()) return "";
        String version = matches.getFirst().version();
        if (version.matches("\\$\\{[^}]+}")) return project.properties().getOrDefault(version.substring(2, version.length() - 1), "");
        return version;
    }

    /** Equality is ordinary pin agreement; every unequal pin needs an exact owner-scoped directed policy entry. */
    public static boolean acceptsVersion(String ownerCoordinate, String declaredDependency, String selectedDependency,
                                         Set<VersionSubstitution> admitted) {
        var observed = new VersionSubstitution(ownerCoordinate, declaredDependency, selectedDependency);
        return declaredDependency.equals(selectedDependency) || Set.copyOf(admitted).contains(observed);
    }

    private static void coordinate(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_][A-Za-z0-9_.-]*:[A-Za-z0-9_][A-Za-z0-9_.-]*:[A-Za-z0-9_][A-Za-z0-9_.-]*"))
            throw new IllegalArgumentException("GOV-MAVEN-COMPATIBILITY: require explicit literal group:artifact:version coordinates");
    }

    private static String query(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("GOV-MAVEN-RULE: dependency selectors and scopes must be explicit");
        return value.strip();
    }
}
