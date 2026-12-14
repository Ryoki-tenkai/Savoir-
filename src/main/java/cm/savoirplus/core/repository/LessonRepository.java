package cm.savoirplus.core.repository;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.Lesson;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Accès aux leçons vidéo.
 */
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    Optional<Lesson> findByChapterAndPosition(Chapter chapter, int position);
}
