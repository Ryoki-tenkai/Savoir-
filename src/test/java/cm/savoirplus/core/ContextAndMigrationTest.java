package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThat;

import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ContextAndMigrationTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private Flyway flyway;

    @Test
    void contextStartsAndMigrationsApplyOnEmptyDatabase() {
        assertThat(flyway.info().applied()).isNotEmpty();

        // Vérifie aussi l'application sur une base H2 vide dédiée
        Flyway freshFlyway = Flyway.configure()
                .dataSource("jdbc:h2:mem:fresh_migration_check;DB_CLOSE_DELAY=-1", "sa", "")
                .locations("classpath:db/migration/core")
                .load();
        int applied = freshFlyway.migrate().migrationsExecuted;
        assertThat(applied).isGreaterThanOrEqualTo(1);
        assertThat(dataSource).isNotNull();
    }
}
