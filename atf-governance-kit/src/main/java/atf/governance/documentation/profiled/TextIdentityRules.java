package atf.governance.documentation.profiled;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Identity matching is mechanical; projects declare their own forbidden identities and provenance exceptions. */
public final class TextIdentityRules {
    private TextIdentityRules() { }

    public static List<String> inspect(String path, String source, Pattern forbidden, boolean excludeRemoteTargets) {
        String identity = excludeRemoteTargets ? source.replaceAll("https?://[^\\s)]+", "") : source;
        var matches = new ArrayList<String>();
        for (String subject : List.of(path, identity)) {
            var matcher = forbidden.matcher(subject);
            if (matcher.find()) matches.add(matcher.group());
        }
        return List.copyOf(matches);
    }
}
