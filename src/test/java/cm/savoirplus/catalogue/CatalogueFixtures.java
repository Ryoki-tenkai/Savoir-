package cm.savoirplus.catalogue;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.Cycle;
import cm.savoirplus.core.model.EducationSystem;
import cm.savoirplus.core.model.Lesson;
import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.model.SchoolClass;
import cm.savoirplus.core.model.Subject;
import cm.savoirplus.core.model.User;
import cm.savoirplus.core.model.UserRole;
import cm.savoirplus.core.model.VideoType;
import cm.savoirplus.core.security.SavoirPlusUserDetails;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.UUID;

/**
 * Jeu de données isolé : chaque instance crée sa propre classe, annulée en fin de test.
 */
final class CatalogueFixtures {

    private final EntityManager em;
    private int position = 0;

    CatalogueFixtures(EntityManager em) {
        this.em = em;
    }

    Chapter chapter() {
        String key = UUID.randomUUID().toString().substring(0, 8);
        EducationSystem system = save(new EducationSystem("Systeme " + key));
        Cycle cycle = save(new Cycle("Cycle " + key, system));
        SchoolClass schoolClass = save(new SchoolClass("Classe " + key, cycle));
        Subject subject = save(new Subject("Matiere " + key, schoolClass));
        return save(new Chapter("Chapitre " + key, 1, subject));
    }

    Lesson lesson(Chapter chapter, String title, LessonStatus status) {
        position++;
        return save(new Lesson(title, "Description de " + title, chapter, position, VideoType.EMBED,
                "https://exemple.org/v", 90, status,
                status == LessonStatus.PUBLISHED ? Instant.now().plusSeconds(position) : null));
    }

    SavoirPlusUserDetails student(SchoolClass schoolClass) {
        return user(UserRole.STUDENT, schoolClass);
    }

    SavoirPlusUserDetails admin() {
        return user(UserRole.ADMIN, null);
    }

    private SavoirPlusUserDetails user(UserRole role, SchoolClass schoolClass) {
        String email = UUID.randomUUID() + "@savoirplus.test";
        return new SavoirPlusUserDetails(save(new User("Test", email, "{noop}x", role, schoolClass)));
    }

    private <E> E save(E entity) {
        em.persist(entity);
        return entity;
    }
}
