package cm.savoirplus.core;

import static org.hamcrest.Matchers.containsString;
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
@ActiveProfiles({"dev", "test"})
class StyleguideDevTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void styleguideLoadsInDevProfile() throws Exception {
        mockMvc.perform(get("/styleguide"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Guide de style Savoir+")));
    }
}
