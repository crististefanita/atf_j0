package atf.governance.documentation;

import java.util.List;
import java.util.Objects;

/** Explicit consumer policy; release and product classification never belong to the engine. */
public record DocumentationProfile(String language, List<String> orientationHeadings,
                                   boolean requireOrientation, boolean rootModuleMap, LegendStyle legendStyle, EdgeLabelPolicy edgeLabelPolicy) {
    public enum LegendStyle { BULLET_ONLY, COMPOSITE, ADJACENT }
    public enum EdgeLabelPolicy { ALL, MULTI_RELATIONSHIP }
    public DocumentationProfile(String language, List<String> headings, boolean required, boolean rootMap) {
        this(language, headings, required, rootMap, LegendStyle.BULLET_ONLY, EdgeLabelPolicy.MULTI_RELATIONSHIP);
    }
    public DocumentationProfile(String language, List<String> headings, boolean required, boolean rootMap, LegendStyle style) {
        this(language, headings, required, rootMap, style, EdgeLabelPolicy.MULTI_RELATIONSHIP);
    }
    public DocumentationProfile {
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(legendStyle, "legendStyle");
        Objects.requireNonNull(edgeLabelPolicy, "edgeLabelPolicy");
        if (!List.of("en", "ro").contains(language)) throw new IllegalArgumentException("GOV-LANGUAGE: expected en or ro");
        orientationHeadings = List.copyOf(orientationHeadings);
        if (orientationHeadings.stream().anyMatch(String::isBlank) || requireOrientation && orientationHeadings.isEmpty())
            throw new IllegalArgumentException("GOV-ORIENTATION: explicit nonblank headings required");
    }
    public DocumentationProfile withLegendStyle(LegendStyle style) {
        return new DocumentationProfile(language, orientationHeadings, requireOrientation, rootModuleMap, style, edgeLabelPolicy);
    }
    public DocumentationProfile withEdgeLabelPolicy(EdgeLabelPolicy policy) {
        return new DocumentationProfile(language, orientationHeadings, requireOrientation, rootModuleMap, legendStyle, policy);
    }
    public static DocumentationProfile defaults(String language) {
        return new DocumentationProfile(language, List.of(language.equals("en") ? "Overview" : "Pe scurt"), true, true);
    }
}
