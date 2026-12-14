package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.Subject;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux chapitres ordonnés d'une matière.
 */
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    Optional<Chapter> findBySubjectAndPosition(Subject subject, int position);
}
