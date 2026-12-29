package cm.savoirplus.catalogue;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.LessonStatus;
import cm.savoirplus.core.model.SchoolClass;
import cm.savoirplus.core.model.Subject;
import cm.savoirplus.core.security.SavoirPlusUserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BrowseTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void studentWalksFromSubjectsToPublishedLessons() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter chapter = data.chapter();
        Subject subject = chapter.getSubject();
        data.lesson(chapter, "Lecon visible", LessonStatus.PUBLISHED);
        data.lesson(chapter, "Lecon brouillon", LessonStatus.DRAFT);
        SavoirPlusUserDetails student = data.student(subject.getSchoolClass());

        mockMvc.perform(get("/catalogue").with(user(student)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(subject.getName())));
        mockMvc.perform(get("/catalogue/matieres/" + subject.getId()).with(user(student)))
                .andExpect(content().string(containsString(chapter.getTitle())));
        mockMvc.perform(get("/catalogue/chapitres/" + chapter.getId()).with(user(student)))
                .andExpect(content().string(containsString("Lecon visible")))
                .andExpect(content().string(not(containsString("Lecon brouillon"))));
    }

    @Test
    void forbiddenOrUnknownIdentifiersReturn404() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        SchoolClass own = data.chapter().getSubject().getSchoolClass();
        Chapter other = data.chapter();
        SchoolClass otherClass = other.getSubject().getSchoolClass();
        SavoirPlusUserDetails student = data.student(own);

        List<String> urls = List.of(
                "/catalogue/classes/" + otherClass.getId(),
                "/catalogue/matieres/" + other.getSubject().getId(),
                "/catalogue/chapitres/" + other.getId(),
                "/catalogue/systemes/" + own.getCycle().getEducationSystem().getId(),
                "/catalogue/cycles/" + own.getCycle().getId(),
                "/catalogue/chapitres/999999999",
                "/catalogue/matieres/abc");
        for (String url : urls) {
            mockMvc.perform(get(url).with(user(student))).andExpect(status().isNotFound());
        }
    }

    @Test
    void adminBrowsesEveryLevel() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter chapter = data.chapter();
        SchoolClass schoolClass = chapter.getSubject().getSchoolClass();
        SavoirPlusUserDetails admin = data.admin();

        mockMvc.perform(get("/catalogue/systemes/" + schoolClass.getCycle().getEducationSystem().getId())
                        .with(user(admin)))
                .andExpect(content().string(containsString(schoolClass.getCycle().getName())));
        mockMvc.perform(get("/catalogue/cycles/" + schoolClass.getCycle().getId()).with(user(admin)))
                .andExpect(content().string(containsString(schoolClass.getName())));
        mockMvc.perform(get("/catalogue/chapitres/" + chapter.getId()).with(user(admin)))
                .andExpect(status().isOk());
    }
}
