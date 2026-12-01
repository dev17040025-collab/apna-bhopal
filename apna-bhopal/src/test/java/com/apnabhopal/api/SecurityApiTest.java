package com.apnabhopal.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.apnabhopal.entity.Role;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Role separation: no token = 401, wrong role = 403. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    AppUserRepository users;
    @Autowired
    JwtService jwt;

    @Test
    void ownerApiWithoutTokenGives401() throws Exception {
        mockMvc.perform(get("/api/owner/businesses"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Pehle login karein"));
    }

    @Test
    void customerCannotOpenAdminApi() throws Exception {
        String customer = TestUsers.bearer(users, jwt, "9811000001", Role.CLIENT);
        mockMvc.perform(get("/api/admin/businesses").header(HttpHeaders.AUTHORIZATION, customer))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Aapko is kaam ki ijazat nahi hai"));
    }

    @Test
    void ownerCannotOpenAdminApi() throws Exception {
        String owner = TestUsers.bearer(users, jwt, "9811000002", Role.OWNER);
        mockMvc.perform(get("/api/admin/businesses").header(HttpHeaders.AUTHORIZATION, owner))
                .andExpect(status().isForbidden());
    }

    @Test
    void fakeTokenGives401() throws Exception {
        mockMvc.perform(get("/api/owner/businesses").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }
}
