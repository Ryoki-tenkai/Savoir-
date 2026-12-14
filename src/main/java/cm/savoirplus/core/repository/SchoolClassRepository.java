package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.Cycle;
import cm.savoirplus.core.model.SchoolClass;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux classes scolaires.
 */
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {

    Optional<SchoolClass> findByCycleAndName(Cycle cycle, String name);

    Optional<SchoolClass> findFirstByName(String name);
}
