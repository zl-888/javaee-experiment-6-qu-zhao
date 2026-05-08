package edu.campus.shared.interfaces.rest.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BearerTokenPresenceFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldAllowPublicAnnouncementApiWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/announcements")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectRequestApiWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/requests/1"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_REQUIRED"))
                .andExpect(jsonPath("$.message", containsString("Authorization: Bearer <token>")))
                .andExpect(jsonPath("$.path").value("/api/v1/requests/1"));
    }

    @Test
    void shouldAllowRequestApiWithAnyNonBlankBearerToken() throws Exception {
        mockMvc.perform(get("/api/v1/requests/999999")
                        .header("Authorization", "Bearer xyz"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
}
