package com.meubolso;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Number createCategory(String token, String json) throws Exception {
        String response = mockMvc.perform(post("/categories")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    @Test
    void createAndListCategory() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(post("/categories")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Mercado", "color": "#22c55e", "monthlyLimit": 500.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Mercado"));

        mockMvc.perform(get("/categories").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Mercado"))
                .andExpect(jsonPath("$[0].color").value("#22c55e"))
                .andExpect(jsonPath("$[0].monthlyLimit").value(500.00));
    }

    @Test
    void updateAndDeleteCategory() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number id = createCategory(token, """
                {"name": "Mercado", "color": "#22c55e", "monthlyLimit": 500}
                """);

        mockMvc.perform(put("/categories/" + id)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Supermercado", "color": "#3b82f6", "monthlyLimit": null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Supermercado"))
                .andExpect(jsonPath("$.monthlyLimit").isEmpty());

        mockMvc.perform(delete("/categories/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/categories/" + id).header("Authorization", token))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotSeeOtherUsersCategory() throws Exception {
        String pedro = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        String ana = TestAuth.registerAndGetToken(mockMvc, "ana@x.com");
        Number id = createCategory(pedro, """
                {"name": "Mercado", "color": "#22c55e"}
                """);

        mockMvc.perform(get("/categories/" + id).header("Authorization", ana))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoria não encontrada"));

        mockMvc.perform(put("/categories/" + id)
                        .header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Hack", "color": "#000000"}
                                """))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/categories/" + id).header("Authorization", ana))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/categories").header("Authorization", ana))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void invalidCategoryReturns400() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(post("/categories")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "color": "azul", "monthlyLimit": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.color").exists())
                .andExpect(jsonPath("$.fields.monthlyLimit").exists());
    }

    @Test
    void listIsOrderedByName() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        createCategory(token, """
                {"name": "Transporte", "color": "#22c55e"}
                """);
        createCategory(token, """
                {"name": "Lazer", "color": "#22c55e"}
                """);
        createCategory(token, """
                {"name": "mercado", "color": "#22c55e"}
                """);

        mockMvc.perform(get("/categories").header("Authorization", token))
                .andExpect(jsonPath("$[0].name").value("Lazer"))
                .andExpect(jsonPath("$[1].name").value("mercado"))
                .andExpect(jsonPath("$[2].name").value("Transporte"));
    }
}
