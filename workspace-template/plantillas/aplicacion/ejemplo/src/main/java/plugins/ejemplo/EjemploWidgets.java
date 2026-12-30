package plugins.ejemplo;

import io.blocktics.platform.widget.PageWidgetDefinition;
import io.blocktics.platform.widget.PageWidgetDefinition.ConfigField;
import io.blocktics.platform.widget.PageWidgetProvider;
import io.blocktics.platform.widget.PageWidgetRenderContext;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Widget para las páginas públicas: muestra los últimos elementos. Los ve cualquier visitante. */
@Component
public class EjemploWidgets implements PageWidgetProvider {

    private static final String CODE = "ejemplo-list";

    private final EjemploService service;

    public EjemploWidgets(EjemploService service) {
        this.service = service;
    }

    @Override
    public List<PageWidgetDefinition> definitions() {
        return List.of(new PageWidgetDefinition(CODE, "Ejemplo: últimos elementos", "Ejemplo",
            "Lista los elementos más recientes.", "clipboard-document-list", List.of("main"),
            Map.of("title", "Últimos elementos"),
            List.of(ConfigField.text("title", "Título", "")),
            List.of("items"), """
                <section>
                  {{#if config.title}}<h2 style="color:var(--bt-text)">{{config.title}}</h2>{{/if}}
                  <ul>{{#each items}}<li style="color:var(--bt-text)">{{title}}</li>{{/each}}</ul>
                </section>
                """));
    }

    /** Handlebars lee mapas, no records. */
    @Override
    public void enrichContext(String code, PageWidgetRenderContext render, Map<String, Object> context) {
        if (CODE.equals(code)) {
            context.put("items", service.latest(render.instanceId(), 10).stream()
                .map(item -> Map.<String, Object>of("title", item.title())).toList());
        }
    }
}
