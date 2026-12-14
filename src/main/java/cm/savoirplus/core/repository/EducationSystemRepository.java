package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.EducationSystem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux sous-systèmes éducatifs.
 */
public interface EducationSystemRepository extends JpaRepository<EducationSystem, Long> {

    Optional<EducationSystem> findByName(String name);
}
