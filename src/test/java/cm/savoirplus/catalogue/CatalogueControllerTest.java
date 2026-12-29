package cm.savoirplus.catalogue;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import cm.savoirplus.core.model.Chapter;
import cm.savoirplus.core.model.Lesson;
import cm.savoirplus.core.model.LessonStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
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
class CatalogueControllerTest {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void homeShowsOwnClassLessonsWithLinkAndHidesTheRest() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter own = data.chapter();
        Lesson visible = data.lesson(own, "Lecon visible", LessonStatus.PUBLISHED);
        data.lesson(own, "Lecon brouillon", LessonStatus.DRAFT);
        data.lesson(data.chapter(), "Lecon interdite", LessonStatus.PUBLISHED);

        mockMvc.perform(get("/accueil").with(user(data.student(own.getSubject().getSchoolClass()))))
                .andExpect(status().isOk())
                .andExpect(view().name("catalogue/accueil"))
                .andExpect(content().string(containsString("Lecon visible")))
                .andExpect(content().string(containsString("href=\"/lecture/" + visible.getId() + "\"")))
                .andExpect(content().string(not(containsString("Lecon brouillon"))))
                .andExpect(content().string(not(containsString("Lecon interdite"))));
    }

    @Test
    void homeKeepsTenNewestLessons() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter own = data.chapter();
        for (int i = 1; i <= 11; i++) {
            data.lesson(own, "Numero-" + i + "-fin", LessonStatus.PUBLISHED);
        }

        mockMvc.perform(get("/accueil").with(user(data.student(own.getSubject().getSchoolClass()))))
                .andExpect(content().string(containsString("Numero-11-fin")))
                .andExpect(content().string(not(containsString("Numero-1-fin"))));
    }

    @Test
    void homeWorksForStudentWithoutLessonAndForAdmin() throws Exception {
        CatalogueFixtures data = new CatalogueFixtures(em);
        Chapter empty = data.chapter();

        mockMvc.perform(get("/accueil").with(user(data.student(empty.getSubject().getSchoolClass()))))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aucune")));
        mockMvc.perform(get("/accueil").with(user(data.admin())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("toutes classes")));
    }
}
