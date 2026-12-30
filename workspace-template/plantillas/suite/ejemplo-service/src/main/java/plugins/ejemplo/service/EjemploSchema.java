package plugins.ejemplo.service;

import org.flywaydb.core.Flyway;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Crea y actualiza las tablas del módulo al cargarlo. Cada cambio va en un archivo nuevo (V2__..., V3__...): uno ya
 * publicado no se edita. Deben servir también a la versión anterior, que vuelve si la nueva no arranca.
 */
@Component
class EjemploSchema {

    EjemploSchema(DataSource dataSource) {
        Flyway.configure(getClass().getClassLoader())
            .dataSource(dataSource)
            .locations("classpath:db/plugin-migration/ejemplo")
            .table("bt_ejemplo_schema_history")
            .baselineOnMigrate(true)
            .baselineVersion("0")
            .load()
            .migrate();
    }
}
