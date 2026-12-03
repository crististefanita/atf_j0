package atf.governance.documentation.html;

import java.io.IOException;
import java.io.StringReader;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

/** Literal HTML tag facts; comments, displayed attribute examples and data-id are not anchors. */
public final class HtmlFacts {
    private HtmlFacts() { }

    public static Set<String> ids(String html) {
        var result = new LinkedHashSet<String>();
        try {
            new ParserDelegator().parse(new StringReader(html), new HTMLEditorKit.ParserCallback() {
                @Override public void handleStartTag(HTML.Tag tag, MutableAttributeSet attributes, int position) { add(attributes); }
                @Override public void handleSimpleTag(HTML.Tag tag, MutableAttributeSet attributes, int position) { add(attributes); }
                private void add(MutableAttributeSet attributes) {
                    Object value = attributes.getAttribute(HTML.Attribute.ID);
                    if (value != null && !value.toString().isBlank()) result.add(value.toString());
                }
            }, true);
        } catch (IOException invalid) {
            throw new IllegalArgumentException("GOV-HTML: unable to inspect supplied HTML text", invalid);
        }
        return Set.copyOf(result);
    }
}
