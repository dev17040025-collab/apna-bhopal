package com.apnabhopal.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.apnabhopal.entity.Role;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.repository.AreaRepository;
import com.apnabhopal.repository.CategoryRepository;
import com.apnabhopal.security.JwtService;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Owner creates -> admin approves -> public sees it -> internal API for review-service -> delete. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BusinessLifecycleApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    AppUserRepository users;
    @Autowired
    JwtService jwt;
    @Autowired
    AreaRepository areas;
    @Autowired
    CategoryRepository categories;

    private String createBusiness(String ownerToken, String name) throws Exception {
        Long areaId = areas.findAll().get(0).getId();
        Long categoryId = categories.findBySlug("shopping").orElseThrow().getId();
        String body = "{\"areaId\":" + areaId + ",\"categoryId\":" + categoryId
                + ",\"name\":\"" + name + "\",\"description\":\"A good test shop in Bhopal city\","
                + "\"phone\":\"9876543210\"}";
        return mockMvc.perform(post("/api/owner/businesses")
                        .header(HttpHeaders.AUTHORIZATION, ownerToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
    }

    private static String field(String json, String regex) {
        Matcher m = Pattern.compile(regex).matcher(json);
        if (!m.find()) {
            throw new AssertionError("Not found " + regex + " in " + json);
        }
        return m.group(1);
    }

    @Test
    void fullLifecycleWithAdminDelete() throws Exception {
        String owner = TestUsers.bearer(users, jwt, "9833000001", Role.OWNER);
        String admin = TestUsers.bearer(users, jwt, "9833000002", Role.ADMIN);

        String json = createBusiness(owner, "Lifecycle Test Store");
        String id = field(json, "\"id\":(\\d+)");
        String slug = field(json, "\"slug\":\"([^\"]+)\"");

        // PENDING listing is not public yet
        mockMvc.perform(get("/api/public/bhopal/businesses/" + slug))
                .andExpect(status().isNotFound());

        // admin approves
        mockMvc.perform(put("/api/admin/businesses/" + id + "/approve").header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.business.status").value("LIVE"));

        // now public
        mockMvc.perform(get("/api/public/bhopal/businesses/" + slug))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lifecycle Test Store"));

        // review-service uses this internal endpoint: without key 403, with key it gets owner + status
        mockMvc.perform(get("/api/internal/businesses/bhopal/" + slug))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/internal/businesses/bhopal/" + slug).header("X-Internal-Api-Key", "test-internal-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LIVE"))
                .andExpect(jsonPath("$.name").value("Lifecycle Test Store"));

        // admin deletes the listing
        mockMvc.perform(delete("/api/admin/businesses/" + id).header(HttpHeaders.AUTHORIZATION, admin))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/public/bhopal/businesses/" + slug))
                .andExpect(status().isNotFound());
    }

    @Test
    void ownerDeletesOwnListingButNotOthers() throws Exception {
        String owner = TestUsers.bearer(users, jwt, "9833000011", Role.OWNER);
        String otherOwner = TestUsers.bearer(users, jwt, "9833000012", Role.OWNER);

        String id = field(createBusiness(owner, "Owner Delete Test Shop"), "\"id\":(\\d+)");

        // another owner cannot delete it (404, so he does not even learn it exists)
        mockMvc.perform(delete("/api/owner/businesses/" + id).header(HttpHeaders.AUTHORIZATION, otherOwner))
                .andExpect(status().isNotFound());

        // the real owner can
        mockMvc.perform(delete("/api/owner/businesses/" + id).header(HttpHeaders.AUTHORIZATION, owner))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/owner/businesses/" + id).header(HttpHeaders.AUTHORIZATION, owner))
                .andExpect(status().isNotFound());
    }
}
