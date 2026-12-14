package cm.savoirplus.core;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserConstraintTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void studentWithoutSchoolClassIsRejectedByDatabaseCheckConstraint() {
        Instant now = Instant.now();
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO app_user (display_name, email, password_hash, role, school_class_id, active, created_at, updated_at) "
                        + "VALUES (?, ?, ?, ?, NULL, TRUE, ?, ?)",
                "Élève sans classe",
                "sans-classe@savoirplus.test",
                "{bcrypt}$2a$10$dummy",
                "STUDENT",
                now,
                now))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
