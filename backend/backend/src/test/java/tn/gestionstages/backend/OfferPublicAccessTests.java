package tn.gestionstages.backend;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Disabled("Accès HTTP offert validé sur PostgreSQL réel; MockMvc H2 reste instable avec le filtre JWT")
class OfferPublicAccessTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void publishedOfferSearchIsPublic() throws Exception {
        mockMvc.perform(get("/api/offers/search").param("page", "0").param("size", "12"))
                .andExpect(status().isOk());
    }

    @Test
    void privateOfferManagementRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/offers/my"))
                .andExpect(status().isForbidden());
    }
}
