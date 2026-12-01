package com.apnabhopal.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Public APIs: no login needed. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PublicApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void bhopalHasTwelveAreas() throws Exception {
        mockMvc.perform(get("/api/cities/bhopal/areas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12));
    }

    @Test
    void unknownCityGives404WithMessage() throws Exception {
        mockMvc.perform(get("/api/cities/indore-xyz/areas"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Sheher nahi mila"));
    }

    @Test
    void categoriesAreListed() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(11));
    }
}
