package edu.sst.volunteershifthub;

import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:lab02;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureMockMvc
class Lab02ApiTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired VolunteerShiftRepository shifts;
    @Autowired OrganizerProfileRepository profiles;

    @BeforeEach
    void clearDatabase() {
        shifts.deleteAll();
        profiles.deleteAll();
    }

    private String profile(String email) {
        return """
                {"organizationName":"River Cleanup Collective","email":"%s",
                 "mission":"Organizes riverside cleanups","causes":["environment","ENVIRONMENT"]}
                """.formatted(email);
    }

    private String shift(long ownerId) {
        return """
                {"title":"Riverside sorting shift","description":"Saturday 09:00 at the east entrance",
                 "causeTags":["cleanup","CLEANUP"],"ownerId":%d}
                """.formatted(ownerId);
    }

    private JsonNode create(String path, String body) throws Exception {
        return json.readTree(mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
    }

    private long owner() throws Exception {
        return create("/api/profiles", profile("river-team@example.test")).get("id").asLong();
    }

    @Test
    void sampleWalkthroughAndDtoShapes() throws Exception {
        long owner = owner();
        JsonNode created = create("/api/listings", shift(owner));
        long id = created.get("id").asLong();
        assertThat(created.size()).isEqualTo(5);
        mvc.perform(get("/api/profiles/" + owner)).andExpect(status().isOk())
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.causes.length()").value(1))
                .andExpect(jsonPath("$.listings").doesNotExist());
        mvc.perform(get("/api/listings/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(owner))
                .andExpect(jsonPath("$.owner").doesNotExist());
        mvc.perform(get("/api/profiles")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/profiles/search").param("tag", "EnViRoNmEnT"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/search").param("tag", "ClEaNuP"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/listings/by-owner/" + owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        create("/api/listings", shift(owner));
        mvc.perform(get("/api/listings/by-owner/" + owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void listsAndWholeTagSearchReturnEmptyArrays() throws Exception {
        for (String path : new String[]{"/api/profiles", "/api/listings"}) {
            mvc.perform(get(path)).andExpect(status().isOk()).andExpect(content().json("[]"));
        }
        long owner = owner();
        mvc.perform(get("/api/listings/by-owner/" + owner)).andExpect(status().isOk()).andExpect(content().json("[]"));
        create("/api/listings", shift(owner));
        for (String path : new String[]{"/api/profiles/search", "/api/listings/search"}) {
            for (String tag : new String[]{"unknown", "clean", "env", "%' OR '1'='1"}) {
                mvc.perform(get(path).param("tag", tag)).andExpect(status().isOk()).andExpect(content().json("[]"));
            }
        }
    }

    @Test
    void putReplacesFullStateAndPreservesGeneratedIds() throws Exception {
        long owner = owner();
        long second = create("/api/profiles", profile("second@example.test")).get("id").asLong();
        long id = create("/api/listings", shift(owner)).get("id").asLong();
        mvc.perform(put("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"organizationName":"Food Collective","email":"food@example.test",
                         "mission":"Feed neighbors","causes":["hunger"]}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(owner))
                .andExpect(jsonPath("$.organizationName").value("Food Collective"))
                .andExpect(jsonPath("$.mission").value("Feed neighbors"))
                .andExpect(jsonPath("$.email").value("food@example.test"))
                .andExpect(jsonPath("$.causes[0]").value("hunger"));
        mvc.perform(put("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Food shift","description":"Sunday 10:00 at pantry",
                         "causeTags":["hunger"],"ownerId":%d}
                        """.formatted(second)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Food shift"))
                .andExpect(jsonPath("$.description").value("Sunday 10:00 at pantry"))
                .andExpect(jsonPath("$.causeTags[0]").value("hunger"))
                .andExpect(jsonPath("$.ownerId").value(second));
        mvc.perform(get("/api/listings/by-owner/" + owner)).andExpect(content().json("[]"));
        mvc.perform(get("/api/listings/by-owner/" + second)).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(put("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON).content("{\"mission\":\"Partial\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Partial\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchPreservesOtherFieldsAndExplicitNullIsIgnored() throws Exception {
        long owner = owner();
        long id = create("/api/listings", shift(owner)).get("id").asLong();
        mvc.perform(patch("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"mission\":\"Updated mission\",\"email\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(owner))
                .andExpect(jsonPath("$.mission").value("Updated mission"))
                .andExpect(jsonPath("$.email").value("river-team@example.test"))
                .andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"))
                .andExpect(jsonPath("$.causes[0]").value("environment"));
        mvc.perform(patch("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Updated title\",\"description\":null,\"ownerId\":null}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.description").value("Saturday 09:00 at the east entrance"))
                .andExpect(jsonPath("$.ownerId").value(owner))
                .andExpect(jsonPath("$.causeTags[0]").value("cleanup"));
        mvc.perform(patch("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.mission").value("Updated mission"));
        mvc.perform(patch("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Updated title"));
    }

    @Test
    void duplicateEmailsConflictOnCreatePutAndPatch() throws Exception {
        long owner = owner();
        long second = create("/api/profiles", profile("other@example.test")).get("id").asLong();
        mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(profile("RIVER-TEAM@EXAMPLE.TEST")))
                .andExpect(status().isConflict());
        mvc.perform(put("/api/profiles/" + second).contentType(MediaType.APPLICATION_JSON).content(profile("RIVER-TEAM@example.test")))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/profiles/" + second).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"river-team@example.test\"}"))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"RIVER-TEAM@example.test\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/profiles/" + second)).andExpect(jsonPath("$.email").value("other@example.test"));
    }

    @Test
    void missingRecordsAndOwnersReturn404() throws Exception {
        long missing = 999999;
        for (String path : new String[]{"/api/profiles/", "/api/listings/"}) {
            mvc.perform(get(path + missing)).andExpect(status().isNotFound());
            mvc.perform(put(path + missing).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isNotFound());
            mvc.perform(patch(path + missing).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isNotFound());
        }
        mvc.perform(get("/api/listings/by-owner/" + missing)).andExpect(status().isNotFound());
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(shift(missing)))
                .andExpect(status().isNotFound());
        long id = create("/api/listings", shift(owner())).get("id").asLong();
        mvc.perform(put("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON).content(shift(missing)))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"ownerId\":999999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputReturns400InsteadOfDatabaseErrors() throws Exception {
        for (String body : new String[]{"{}", "null", "{", profile("bad"), profile("a@@example.test"),
                profile("a b@example.test"), profile("x@example.test").replace("River Cleanup Collective", " "),
                profile("x@example.test").replace("Organizes riverside cleanups", "x".repeat(1001)),
                profile("x@example.test").replace("[\"environment\",\"ENVIRONMENT\"]", "[]")}) {
            mvc.perform(post("/api/profiles").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        long owner = owner();
        for (String body : new String[]{"{}", "null", "{", shift(0), shift(-1),
                shift(owner).replace("Riverside sorting shift", " "),
                shift(owner).replace("Saturday 09:00 at the east entrance", "x".repeat(2001)),
                shift(owner).replace("[\"cleanup\",\"CLEANUP\"]", "[null]"),
                shift(owner).replace("[\"cleanup\",\"CLEANUP\"]", "[]")}) {
            mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
        for (String path : new String[]{"/api/profiles", "/api/listings"}) {
            mvc.perform(get(path + "/search")).andExpect(status().isBadRequest());
            mvc.perform(get(path + "/search").param("tag", " ")).andExpect(status().isBadRequest());
            mvc.perform(get(path + "/abc")).andExpect(status().isBadRequest());
            mvc.perform(get(path + "/0")).andExpect(status().isBadRequest());
        }
    }

    @Test
    void invalidPatchRollsBackEarlierChanges() throws Exception {
        long owner = owner();
        long id = create("/api/listings", shift(owner)).get("id").asLong();
        mvc.perform(patch("/api/profiles/" + owner).contentType(MediaType.APPLICATION_JSON)
                .content("{\"organizationName\":\"Changed\",\"causes\":[]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/profiles/" + owner)).andExpect(jsonPath("$.organizationName").value("River Cleanup Collective"));
        mvc.perform(patch("/api/listings/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Changed\",\"ownerId\":999999}"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/listings/" + id)).andExpect(jsonPath("$.title").value("Riverside sorting shift"));
    }
}
