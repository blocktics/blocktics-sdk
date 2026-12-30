package plugins.ejemplo.service;

import plugins.ejemplo.api.EjemploItem;
import plugins.ejemplo.api.EjemploService;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Reglas y datos. Toda consulta filtra por instance_id: es lo que separa los datos de cada instancia. */
@Service
@DependsOn("ejemploSchema")
public class JdbcEjemploService implements EjemploService {

    static final int MAX_TITLE = 200;

    private final JdbcClient jdbc;

    public JdbcEjemploService(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<EjemploItem> latest(UUID instanceId, int limit) {
        return jdbc.sql("SELECT id, title FROM bt_ejemplo_items WHERE instance_id = ? ORDER BY created_at DESC LIMIT ?")
            .params(instanceId, limit)
            .query((rs, n) -> new EjemploItem(rs.getObject("id", UUID.class), rs.getString("title")))
            .list();
    }

    @Override
    @Transactional
    public void add(UUID instanceId, String title) {
        jdbc.sql("INSERT INTO bt_ejemplo_items (id, instance_id, title) VALUES (?, ?, ?)")
            .params(UUID.randomUUID(), instanceId, validTitle(title))
            .update();
    }

    @Override
    @Transactional
    public void delete(UUID instanceId, UUID id) {
        jdbc.sql("DELETE FROM bt_ejemplo_items WHERE instance_id = ? AND id = ?").params(instanceId, id).update();
    }

    static String validTitle(String title) {
        String clean = title == null ? "" : title.strip();
        if (clean.isEmpty() || clean.length() > MAX_TITLE) {
            throw new IllegalArgumentException("Escribe un título de hasta " + MAX_TITLE + " caracteres.");
        }
        return clean;
    }
}
