package plugins.ejemplo;

import io.blocktics.platform.widget.PageWidgetDefinition;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EjemploWidgetsTest {

    @Test
    void everyFieldIsUsedByTheTemplate() {
        PageWidgetDefinition widget = new EjemploWidgets().definitions().getFirst();
        widget.configSchema().forEach(field ->
            assertTrue(widget.defaultTemplate().contains("config." + field.key()), field.key()));
    }
}
