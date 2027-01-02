package tn.esprit.autoloc.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.AbstractDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

/** Envoie chaque requête HTTP vers la base du visiteur qui l'a faite. */
@Configuration
@Profile("demo")
public class DemoConfig {

    static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    @Bean
    public DataSource dataSource(DemoSessions sessions) {
        return new AbstractDataSource() {
            private DataSource target() {
                String id = CURRENT.get();
                return id == null ? sessions.template() : sessions.dataSource(id);
            }

            @Override
            public Connection getConnection() throws SQLException {
                return target().getConnection();
            }

            @Override
            public Connection getConnection(String username, String password) throws SQLException {
                return getConnection();
            }
        };
    }
}
