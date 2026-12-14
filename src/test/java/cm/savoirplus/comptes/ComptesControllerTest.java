package cm.savoirplus.comptes;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ComptesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void comptesPlaceholderPageLoadsForAuthenticatedUser() throws Exception {
        mockMvc.perform(get("/comptes").with(user("eleve@test").roles("STUDENT")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Module Comptes")));
    }
}
