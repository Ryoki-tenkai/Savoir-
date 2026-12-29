package cm.savoirplus.catalogue.repository;

import cm.savoirplus.catalogue.service.LessonSummary;
import cm.savoirplus.core.model.Lesson;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Lecture des leçons PUBLISHED, toujours filtrées par le périmètre de visibilité.
 */
public interface CatalogueLessonRepository extends Repository<Lesson, Long> {

    @Query("""
            select new cm.savoirplus.catalogue.service.LessonSummary(
                l.id, l.title, s.name, ch.title, c.name, l.durationSeconds)
            from Lesson l
            join l.chapter ch
            join ch.subject s
            join s.schoolClass c
            where l.status = cm.savoirplus.core.model.LessonStatus.PUBLISHED
              and (:allClasses = true or c.id = :classId)
            order by l.publishedAt desc nulls last, l.id desc
            """)
    List<LessonSummary> findLatest(
            @Param("allClasses") boolean allClasses,
            @Param("classId") long classId,
            Pageable pageable);

    @Query(value = """
            select new cm.savoirplus.catalogue.service.LessonSummary(
                l.id, l.title, s.name, ch.title, c.name, l.durationSeconds)
            from Lesson l
            join l.chapter ch
            join ch.subject s
            join s.schoolClass c
            where l.status = cm.savoirplus.core.model.LessonStatus.PUBLISHED
              and (:allClasses = true or c.id = :classId)
              and ch.id = :chapterId
            order by l.position
            """,
            countQuery = """
            select count(l) from Lesson l
            where l.status = cm.savoirplus.core.model.LessonStatus.PUBLISHED
              and (:allClasses = true or l.chapter.subject.schoolClass.id = :classId)
              and l.chapter.id = :chapterId
            """)
    Page<LessonSummary> findByChapter(
            @Param("allClasses") boolean allClasses,
            @Param("classId") long classId,
            @Param("chapterId") long chapterId,
            Pageable pageable);

    @Query(value = """
            select new cm.savoirplus.catalogue.service.LessonSummary(
                l.id, l.title, s.name, ch.title, c.name, l.durationSeconds)
            from Lesson l
            join l.chapter ch
            join ch.subject s
            join s.schoolClass c
            where l.status = cm.savoirplus.core.model.LessonStatus.PUBLISHED
              and (:allClasses = true or c.id = :classId)
              and (:anySubject = true or s.id = :subjectId)
              and (:anyChapter = true or ch.id = :chapterId)
              and (lower(l.title) like :pattern escape '!'
                   or lower(l.description) like :pattern escape '!')
            order by l.publishedAt desc nulls last, l.id desc
            """,
            countQuery = """
            select count(l) from Lesson l
            join l.chapter ch
            join ch.subject s
            where l.status = cm.savoirplus.core.model.LessonStatus.PUBLISHED
              and (:allClasses = true or s.schoolClass.id = :classId)
              and (:anySubject = true or s.id = :subjectId)
              and (:anyChapter = true or ch.id = :chapterId)
              and (lower(l.title) like :pattern escape '!'
                   or lower(l.description) like :pattern escape '!')
            """)
    Page<LessonSummary> search(
            @Param("allClasses") boolean allClasses,
            @Param("classId") long classId,
            @Param("anySubject") boolean anySubject,
            @Param("subjectId") long subjectId,
            @Param("anyChapter") boolean anyChapter,
            @Param("chapterId") long chapterId,
            @Param("pattern") String pattern,
            Pageable pageable);
}
