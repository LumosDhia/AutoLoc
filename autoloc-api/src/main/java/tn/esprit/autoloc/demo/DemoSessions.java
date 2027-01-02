package tn.esprit.autoloc.demo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bases privées des visiteurs. Une base est supprimée après {@code idle} sans nouvelles
 * du navigateur, et au plus tard {@code max} après sa création.
 */
@Component
@Profile("demo")
public class DemoSessions {

    public static final class Session {
        final String id = UUID.randomUUID().toString().replace("-", "");
        final Instant created = Instant.now();
        volatile Instant lastSeen = created;
        volatile int writes;
        private DataSource dataSource;
        private String ip;

        public String id() {
            return id;
        }
    }

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final DataSource template = database("template");
    private final Duration idle;
    private final Duration max;
    private final int maxSessions;
    private volatile List<String> schema;

    public DemoSessions(@Value("${autoloc.demo.idle-minutes}") long idleMinutes,
                        @Value("${autoloc.demo.max-minutes}") long maxMinutes,
                        @Value("${autoloc.demo.max-sessions}") int maxSessions) {
        this.idle = Duration.ofMinutes(idleMinutes);
        this.max = Duration.ofMinutes(maxMinutes);
        this.maxSessions = maxSessions;
    }

    private static DataSource database(String name) {
        // Pilote H2 chargé par DriverManager : il n'est présent qu'à l'exécution.
        return new DriverManagerDataSource("jdbc:h2:mem:" + name + ";MODE=MariaDB;DB_CLOSE_DELAY=-1", "sa", "");
    }

    DataSource template() {
        return template;
    }

    public Session find(String id) {
        Session s = id == null ? null : sessions.get(id);
        if (s == null || expired(s, Instant.now())) {
            return null;
        }
        s.lastSeen = Instant.now();
        return s;
    }

    /** Nouvelle base avec le schéma et les données d'exemple, ou {@code null} si la démo est pleine. */
    public synchronized Session create(String ip) {
        reap();
        // Une même adresse ne peut pas remplir la démo : au-delà de 5, sa plus ancienne base part.
        List<Session> own = sessions.values().stream().filter(s -> s.ip.equals(ip))
                .sorted(Comparator.comparing(s -> s.lastSeen)).toList();
        if (own.size() >= 5) {
            drop(own.get(0));
            sessions.remove(own.get(0).id);
        }
        if (sessions.size() >= maxSessions) {
            return null;
        }
        if (schema == null) {
            // Hibernate a créé le schéma dans la base modèle : on le recopie tel quel.
            schema = new JdbcTemplate(template).queryForList("SCRIPT NODATA NOPASSWORDS NOSETTINGS", String.class)
                    .stream().filter(sql -> !sql.startsWith("CREATE USER") && !sql.startsWith("--")).toList();
        }
        Session s = new Session();
        s.ip = ip;
        s.dataSource = database("s" + s.id);
        JdbcTemplate jdbc = new JdbcTemplate(s.dataSource);
        schema.forEach(jdbc::execute);
        new ResourceDatabasePopulator(false, false, "UTF-8", new ClassPathResource("demo/seed.sql"))
                .execute(s.dataSource);
        sessions.put(s.id, s);
        return s;
    }

    DataSource dataSource(String id) {
        Session s = sessions.get(id);
        if (s == null) {
            throw new IllegalStateException("Demo session expired");
        }
        return s.dataSource;
    }

    public long secondsLeft(Session s) {
        return Math.max(0, Duration.between(Instant.now(), s.created.plus(max)).toSeconds());
    }

    public long idleMinutes() {
        return idle.toMinutes();
    }

    private boolean expired(Session s, Instant now) {
        return s.lastSeen.plus(idle).isBefore(now) || s.created.plus(max).isBefore(now);
    }

    private static void drop(Session s) {
        new JdbcTemplate(s.dataSource).execute("SHUTDOWN");
    }

    @Scheduled(fixedDelay = 30_000)
    public synchronized void reap() {
        Instant now = Instant.now();
        sessions.values().removeIf(s -> {
            if (!expired(s, now)) {
                return false;
            }
            drop(s);
            return true;
        });
    }
}
