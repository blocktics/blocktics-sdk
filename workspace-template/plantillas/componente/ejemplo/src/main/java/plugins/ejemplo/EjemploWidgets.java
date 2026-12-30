package plugins.ejemplo;

import io.blocktics.platform.widget.PageWidgetDefinition;
import io.blocktics.platform.widget.PageWidgetDefinition.ConfigField;
import io.blocktics.platform.widget.PageWidgetProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Widget que se arrastra a una página. {{config.x}} es lo que escribe quien edita, ya escapado. */
@Component
public class EjemploWidgets implements PageWidgetProvider {

    @Override
    public List<PageWidgetDefinition> definitions() {
        return List.of(new PageWidgetDefinition("ejemplo-notice", "Ejemplo: aviso", "Ejemplo",
            "Un aviso con título y texto.", "megaphone", List.of("main"),
            Map.of("title", "Título del aviso", "text", "Texto del aviso"),
            List.of(ConfigField.text("title", "Título", ""), ConfigField.textarea("text", "Texto", "")),
            List.of(), """
                <aside style="padding:1.5rem;border:1px solid var(--bt-border);border-radius:1rem;background:var(--bt-card)">
                  {{#if config.title}}<h2 style="color:var(--bt-text)">{{config.title}}</h2>{{/if}}
                  <p style="color:var(--bt-text-muted)">{{config.text}}</p>
                </aside>
                """));
    }
}
