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
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Number create(String token, String path, String json) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    private Number createCategory(String token, String name) throws Exception {
        return create(token, "/categories", """
                {"name": "%s", "color": "#22c55e"}
                """.formatted(name));
    }

    private Number createTransaction(String token, Number categoryId, String date, String amount) throws Exception {
        return create(token, "/transactions", """
                {"description": "Compra", "amount": %s, "type": "EXPENSE", "date": "%s", "categoryId": %s}
                """.formatted(amount, date, categoryId));
    }

    @Test
    void createTransactionInOwnCategory() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number categoryId = createCategory(token, "Mercado");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Feira", "amount": 95.90, "type": "EXPENSE",
                                 "date": "2026-12-03", "categoryId": %s}
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(95.90))
                .andExpect(jsonPath("$.date").value("2026-12-03"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.categoryName").value("Mercado"))
                .andExpect(jsonPath("$.categoryColor").value("#22c55e"));
    }

    @Test
    void updateAndDeleteTransaction() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number mercado = createCategory(token, "Mercado");
        Number salario = createCategory(token, "Salário");
        Number id = createTransaction(token, mercado, "2026-12-03", "10");

        mockMvc.perform(put("/transactions/" + id)
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Salário", "amount": 1500, "type": "INCOME",
                                 "date": "2026-12-05", "categoryId": %s}
                                """.formatted(salario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("INCOME"))
                .andExpect(jsonPath("$.categoryName").value("Salário"));

        mockMvc.perform(delete("/transactions/" + id).header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/transactions/" + id).header("Authorization", token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Lançamento não encontrado"));
    }

    @Test
    void cannotUseOtherUsersCategory() throws Exception {
        String pedro = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        String ana = TestAuth.registerAndGetToken(mockMvc, "ana@x.com");
        Number categoriaDoPedro = createCategory(pedro, "Mercado");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "X", "amount": 10, "type": "EXPENSE",
                                 "date": "2026-12-03", "categoryId": %s}
                                """.formatted(categoriaDoPedro)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoria não encontrada"));
    }

    @Test
    void invalidTransactionReturns400() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(post("/transactions")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "", "amount": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.description").exists())
                .andExpect(jsonPath("$.fields.amount").exists())
                .andExpect(jsonPath("$.fields.type").exists())
                .andExpect(jsonPath("$.fields.date").exists())
                .andExpect(jsonPath("$.fields.categoryId").exists());

        mockMvc.perform(post("/transactions")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "A", "amount": -5, "type": "EXPENSE", "date": "2026-12-03", "categoryId": 1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.amount").exists());

        mockMvc.perform(post("/transactions")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "A", "amount": 5, "type": "OUTRO", "date": "2026-12-03", "categoryId": 1}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void filterByMonth() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number categoryId = createCategory(token, "Mercado");
        createTransaction(token, categoryId, "2026-11-30", "1");
        createTransaction(token, categoryId, "2026-12-01", "2");
        createTransaction(token, categoryId, "2026-12-31", "3");

        mockMvc.perform(get("/transactions").param("month", "2026-12").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].date").value("2026-12-31"))
                .andExpect(jsonPath("$[1].date").value("2026-12-01"));

        mockMvc.perform(get("/transactions").param("month", "dezembro").header("Authorization", token))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Mês inválido. Use o formato AAAA-MM"));
    }

    @Test
    void deletingCategoryDeletesItsTransactions() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number mercado = createCategory(token, "Mercado");
        Number lazer = createCategory(token, "Lazer");
        createTransaction(token, mercado, "2026-12-01", "10");
        createTransaction(token, lazer, "2026-12-02", "20");

        mockMvc.perform(delete("/categories/" + mercado).header("Authorization", token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/transactions").param("month", "2026-12").header("Authorization", token))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Lazer"));
    }

    @Test
    void userCannotSeeOtherUsersTransaction() throws Exception {
        String pedro = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        String ana = TestAuth.registerAndGetToken(mockMvc, "ana@x.com");
        Number id = createTransaction(pedro, createCategory(pedro, "Mercado"), "2026-12-01", "10");

        mockMvc.perform(get("/transactions/" + id).header("Authorization", ana))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/transactions/" + id).header("Authorization", ana))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/transactions").param("month", "2026-12").header("Authorization", ana))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
