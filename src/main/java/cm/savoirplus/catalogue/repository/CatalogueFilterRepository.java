package cm.savoirplus.catalogue.repository;

import cm.savoirplus.catalogue.service.FilterOption;
import cm.savoirplus.core.model.Subject;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

/**
 * Listes de filtres de la recherche, limitées au périmètre visible.
 */
public interface CatalogueFilterRepository extends Repository<Subject, Long> {

    @Query("""
            select new cm.savoirplus.catalogue.service.FilterOption(s.id, s.name, '', c.name)
            from Subject s join s.schoolClass c
            where (:allClasses = true or c.id = :classId)
            order by c.name, s.name
            """)
    List<FilterOption> subjects(@Param("allClasses") boolean allClasses, @Param("classId") long classId);

    @Query("""
            select new cm.savoirplus.catalogue.service.FilterOption(ch.id, ch.title, s.name, c.name)
            from Chapter ch join ch.subject s join s.schoolClass c
            where (:allClasses = true or c.id = :classId)
            order by c.name, s.name, ch.position
            """)
    List<FilterOption> chapters(@Param("allClasses") boolean allClasses, @Param("classId") long classId);
}
