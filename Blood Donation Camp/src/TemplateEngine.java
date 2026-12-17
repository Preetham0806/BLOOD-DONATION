import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads the HTML template files from web/pages/ (UTF-8) and fills the
 * {{PLACEHOLDER}} spots with real values. This keeps the HTML in separate
 * files and the Java logic separate.
 */
public class TemplateEngine {

    private static final String TEMPLATE_FOLDER = "web/pages";
    private final Map<String, String> cache = new HashMap<>();

    /** Reads a template once and remembers it. */
    private String loadTemplate(String fileName) throws IOException {
        String cached = cache.get(fileName);
        if (cached != null) {
            return cached;
        }
        Path path = Path.of(TEMPLATE_FOLDER, fileName);
        String content = Files.readString(path, StandardCharsets.UTF_8);
        cache.put(fileName, content);
        return content;
    }

    /** Replaces every {{KEY}} in the template with values.get(KEY). */
    public String render(String fileName, Map<String, String> values) throws IOException {
        String html = loadTemplate(fileName);
        for (Map.Entry<String, String> entry : values.entrySet()) {
            html = html.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return html;
    }

    /** Convenience version when only the message block differs. */
    public String render(String fileName, String messageHtml) throws IOException {
        Map<String, String> values = new HashMap<>();
        values.put("MESSAGE", messageHtml);
        return render(fileName, values);
    }
}
