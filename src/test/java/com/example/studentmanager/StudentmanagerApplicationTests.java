package com.example.studentmanager;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

@ActiveProfiles("test")
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:studenttest;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop", "app.demo.seed=false"
})
@AutoConfigureMockMvc
class StudentmanagerApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void crudAndSearch() throws Exception {
        String body = """
            {"studentCode":"SVTEST","fullName":"Nguyen Van Test","email":"test@example.com","phone":"0901234567","className":"C2024A"}
            """;
        String result = mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String id = json.readTree(result).get("id").asText();
        mvc.perform(get("/api/students/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.studentCode").value("SVTEST"));
        mvc.perform(get("/api/students").param("keyword", "svtest")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(put("/api/students/" + id).contentType(MediaType.APPLICATION_JSON).content(body.replace("C2024A", "C2024B")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.className").value("C2024B"));
        mvc.perform(get("/students").param("edit", id)).andExpect(status().isOk())
                .andExpect(content().string(containsString("/students/edit/" + id)));
        mvc.perform(post("/students/edit/" + id).param("studentCode", "SVTEST").param("fullName", "Edited Name")
                .param("email", "test@example.com").param("phone", "0901234567").param("className", "C2024C"))
                .andExpect(redirectedUrl("/students"));
        mvc.perform(get("/api/students/" + id)).andExpect(jsonPath("$.fullName").value("Edited Name"));
        mvc.perform(delete("/api/students/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/students/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void classesCrudAndMembership() throws Exception {
        String cls = "{\"className\":\"TEST-CLASS\"}";
        String result = mvc.perform(post("/api/classes").contentType(MediaType.APPLICATION_JSON).content(cls))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = json.readTree(result).get("id").asText();
        mvc.perform(get("/api/classes/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.className").value("TEST-CLASS"));
        mvc.perform(post("/api/classes").contentType(MediaType.APPLICATION_JSON).content(cls)).andExpect(status().isConflict());
        String student = "{\"studentCode\":\"CLTEST\",\"fullName\":\"Class Test\",\"email\":\"ct@example.com\",\"className\":\"TEST-CLASS\"}";
        String studentResult = mvc.perform(post("/api/students").contentType(MediaType.APPLICATION_JSON).content(student))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String sid = json.readTree(studentResult).get("id").asText();
        mvc.perform(delete("/api/classes/" + id)).andExpect(status().isConflict());
        mvc.perform(put("/api/classes/" + id).contentType(MediaType.APPLICATION_JSON).content(cls.replace("TEST-CLASS", "RENAMED-CLASS")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.className").value("RENAMED-CLASS"));
        mvc.perform(get("/api/students/" + sid)).andExpect(jsonPath("$.className").value("RENAMED-CLASS"));
        mvc.perform(delete("/api/students/" + sid)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/classes/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/classes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void pagesAndSwagger() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/students"));
        mvc.perform(get("/students")).andExpect(status().isOk()).andExpect(view().name("students"))
                .andExpect(content().string(containsString("Test API")))
                .andExpect(content().string(containsString("/swagger-ui/index.html")))
                .andExpect(content().string(not(containsString("class=\"sidebar\""))));
        mvc.perform(get("/students/admin")).andExpect(status().isOk()).andExpect(view().name("dashboard"));
        mvc.perform(get("/students/basic")).andExpect(status().isOk()).andExpect(view().name("students"));
        mvc.perform(get("/css/dashboard.css")).andExpect(status().isOk());
        mvc.perform(get("/js/dashboard.js")).andExpect(status().isOk());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/classes']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/classes/{id}']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/students'].get").exists())
                .andExpect(jsonPath("$.paths['/api/students'].post").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].put").exists())
                .andExpect(jsonPath("$.paths['/api/students/{id}'].delete").exists());
    }
}
