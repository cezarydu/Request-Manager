package pl.cezary.requestmanagement;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RequestManagementApiTest {

    @Autowired
    MockMvc mvc;

    String auth;

    @BeforeEach
    void login() throws Exception {
        String creds = """
            {"username":"user-%s","password":"secret123"}""".formatted(UUID.randomUUID());
        mvc.perform(post("/auth/register").contentType(APPLICATION_JSON).content(creds))
                .andExpect(status().isCreated());
        String res = mvc.perform(post("/auth/login").contentType(APPLICATION_JSON).content(creds))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        auth = "Bearer " + JsonPath.read(res, "$.accessToken");
    }

    @Test
    void logoutRevokesToken() throws Exception {
        mvc.perform(get("/requests").header(AUTHORIZATION, auth)).andExpect(status().isOk());
        mvc.perform(post("/auth/logout").header(AUTHORIZATION, auth)).andExpect(status().isNoContent());
        mvc.perform(get("/requests").header(AUTHORIZATION, auth)).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/logout").header(AUTHORIZATION, auth)).andExpect(status().isUnauthorized());
    }

    @Test
    void requiresToken() throws Exception {
        mvc.perform(get("/requests")).andExpect(status().isUnauthorized());
    }

    @Test
    void fullLifecycleToPublished() throws Exception {
        long id = create("happy-path");
        action(id, "verify").andExpect(status().isOk()).andExpect(jsonPath("$.state").value("VERIFIED"));
        action(id, "accept").andExpect(status().isOk()).andExpect(jsonPath("$.state").value("ACCEPTED"));
        action(id, "publish").andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("PUBLISHED"))
                .andExpect(jsonPath("$.publicationId", notNullValue()));

        mvc.perform(get("/requests/{id}/history", id).header(AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[3].fromState").value("ACCEPTED"))
                .andExpect(jsonPath("$[3].toState").value("PUBLISHED"));
    }

    @Test
    void illegalTransitionReturns409() throws Exception {
        long id = create("illegal");
        action(id, "accept").andExpect(status().isConflict());
        action(id, "publish").andExpect(status().isConflict());
    }

    @Test
    void deleteRequiresReason() throws Exception {
        long id = create("to-delete");
        mvc.perform(post("/requests/{id}/delete", id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/requests/{id}/delete", id).header(AUTHORIZATION, auth)
                        .contentType(APPLICATION_JSON).content("{\"reason\":\"duplicate\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("DELETED"))
                .andExpect(jsonPath("$.reason").value("duplicate"));
    }

    @Test
    void patchWithStaleVersionReturns409() throws Exception {
        long id = create("versioned");
        patch(id, "{\"name\":\"v1\",\"version\":0}").andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));
        patch(id, "{\"name\":\"v2\",\"version\":0}").andExpect(status().isConflict());
    }

    @Test
    void searchFiltersByNameAndState() throws Exception {
        String unique = "filter-" + UUID.randomUUID();
        long id = create(unique);
        create(unique + "-other");
        action(id, "verify");

        mvc.perform(get("/requests").header(AUTHORIZATION, auth)
                        .param("name", unique).param("state", "VERIFIED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(10));
    }

    private long create(String name) throws Exception {
        String res = mvc.perform(post("/requests").header(AUTHORIZATION, auth).contentType(APPLICATION_JSON)
                        .content("{\"name\":\"%s\",\"body\":\"some body\"}".formatted(name)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(res, "$.id")).longValue();
    }

    private ResultActions action(long id, String action) throws Exception {
        return mvc.perform(post("/requests/{id}/{action}", id, action).header(AUTHORIZATION, auth));
    }

    private ResultActions patch(long id, String json) throws Exception {
        return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .patch("/requests/{id}", id).header(AUTHORIZATION, auth)
                .contentType(APPLICATION_JSON).content(json));
    }
}
