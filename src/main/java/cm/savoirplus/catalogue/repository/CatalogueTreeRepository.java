package cm.savoirplus.catalogue.repository;

import cm.savoirplus.catalogue.service.ChapterPath;
import cm.savoirplus.catalogue.service.ClassPath;
import cm.savoirplus.catalogue.service.CyclePath;
import cm.savoirplus.catalogue.service.NamedItem;
import cm.savoirplus.catalogue.service.SubjectPath;
import cm.savoirplus.core.model.Subject;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Arborescence du catalogue. Les droits d'accès sont vérifiés par BrowseService.
 */
public interface CatalogueTreeRepository extends Repository<Subject, Long> {

    @Query("select new cm.savoirplus.catalogue.service.NamedItem(e.id, e.name) from EducationSystem e order by e.name")
    List<NamedItem> systems();

    @Query("select new cm.savoirplus.catalogue.service.NamedItem(e.id, e.name) from EducationSystem e where e.id = :id")
    Optional<NamedItem> system(@Param("id") long id);

    @Query("""
            select new cm.savoirplus.catalogue.service.NamedItem(y.id, y.name) from Cycle y
            where y.educationSystem.id = :id order by y.name
            """)
    List<NamedItem> cycles(@Param("id") long systemId);

    @Query("""
            select new cm.savoirplus.catalogue.service.NamedItem(c.id, c.name) from SchoolClass c
            where c.cycle.id = :id order by c.name
            """)
    List<NamedItem> classes(@Param("id") long cycleId);

    @Query("""
            select new cm.savoirplus.catalogue.service.NamedItem(s.id, s.name) from Subject s
            where s.schoolClass.id = :id order by s.name
            """)
    List<NamedItem> subjects(@Param("id") long classId);

    @Query("""
            select new cm.savoirplus.catalogue.service.NamedItem(ch.id, ch.title) from Chapter ch
            where ch.subject.id = :id order by ch.position
            """)
    List<NamedItem> chapters(@Param("id") long subjectId);

    @Query("""
            select new cm.savoirplus.catalogue.service.CyclePath(e.id, e.name, y.id, y.name)
            from Cycle y join y.educationSystem e where y.id = :id
            """)
    Optional<CyclePath> cyclePath(@Param("id") long cycleId);

    @Query("""
            select new cm.savoirplus.catalogue.service.ClassPath(e.id, e.name, y.id, y.name, c.id, c.name)
            from SchoolClass c join c.cycle y join y.educationSystem e where c.id = :id
            """)
    Optional<ClassPath> classPath(@Param("id") long classId);

    @Query("""
            select new cm.savoirplus.catalogue.service.SubjectPath(s.id, s.name, s.schoolClass.id)
            from Subject s where s.id = :id
            """)
    Optional<SubjectPath> subjectPath(@Param("id") long subjectId);

    @Query("""
            select new cm.savoirplus.catalogue.service.ChapterPath(ch.id, ch.title, ch.subject.id)
            from Chapter ch where ch.id = :id
            """)
    Optional<ChapterPath> chapterPath(@Param("id") long chapterId);
}
