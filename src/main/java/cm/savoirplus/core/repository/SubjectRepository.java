package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.SchoolClass;
import cm.savoirplus.core.model.Subject;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux matières par classe.
 */
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findBySchoolClassAndName(SchoolClass schoolClass, String name);
}
