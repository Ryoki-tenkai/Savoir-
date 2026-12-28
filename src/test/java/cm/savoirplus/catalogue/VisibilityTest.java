package cm.savoirplus.catalogue;

import static org.assertj.core.api.Assertions.assertThat;

import cm.savoirplus.catalogue.repository.CatalogueLessonRepository;
import cm.savoirplus.catalogue.service.LessonSummary;
import cm.savoirplus.catalogue.service.VisibilityScope;
import cm.savoirplus.catalogue.service.VisibilityService;
import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.security.SavoirPlusUserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class VisibilityTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private VisibilityService visibility;

    @Autowired
    private CatalogueLessonRepository lessons;

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void studentSeesOnlyPublishedLessonsOfOwnClass() {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter own = data.chapter();
        Chapter other = data.chapter();
        data.lesson(own, "Visible", LessonStatus.PUBLISHED);
        data.lesson(own, "Brouillon", LessonStatus.DRAFT);
        data.lesson(other, "Autre classe", LessonStatus.PUBLISHED);
        login(data.student(own.getSubject().getSchoolClass()));

        VisibilityScope scope = visibility.currentScope();

        assertThat(scope.allows(other.getSubject().getSchoolClass().getId())).isFalse();
        assertThat(latest(scope)).extracting(LessonSummary::title).containsExactly("Visible");
    }

    @Test
    void adminSeesEveryClassButNeverDrafts() {
        CatalogueFixtures data = new CatalogueFixtures(em);
        data.lesson(data.chapter(), "Lecon A", LessonStatus.PUBLISHED);
        data.lesson(data.chapter(), "Lecon B", LessonStatus.PUBLISHED);
        data.lesson(data.chapter(), "Lecon C", LessonStatus.DRAFT);
        login(data.admin());

        assertThat(latest(visibility.currentScope()))
                .extracting(LessonSummary::title)
                .contains("Lecon A", "Lecon B")
                .doesNotContain("Lecon C");
    }

    @Test
    void anonymousUserSeesNothing() {
        assertThat(visibility.currentScope()).isEqualTo(VisibilityScope.none());
    }

    private List<LessonSummary> latest(VisibilityScope scope) {
        return lessons.findLatest(scope.allClasses(), scope.classId(), PageRequest.of(0, 50));
    }

    private void login(SavoirPlusUserDetails user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }
}
