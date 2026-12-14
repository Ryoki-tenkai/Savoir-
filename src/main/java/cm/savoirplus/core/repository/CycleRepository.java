package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.Cycle;
import cm.savoirplus.core.model.EducationSystem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux cycles d'enseignement.
 */
public interface CycleRepository extends JpaRepository<Cycle, Long> {

    Optional<Cycle> findByEducationSystemAndName(EducationSystem educationSystem, String name);
}
