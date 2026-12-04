package com.meubolso;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private Number createCategory(String token, String name, String limit) throws Exception {
        String response = mockMvc.perform(post("/categories")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "%s", "color": "#22c55e", "monthlyLimit": %s}
                                """.formatted(name, limit)))
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    private void createTransaction(String token, Number categoryId, String type, String amount, String date)
            throws Exception {
        mockMvc.perform(post("/transactions")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"description": "Item", "amount": %s, "type": "%s", "date": "%s", "categoryId": %s}
                                """.formatted(amount, type, date, categoryId)))
                .andExpect(status().isCreated());
    }

    @Test
    void dashboardTotals() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number salario = createCategory(token, "Salário", "null");
        Number mercado = createCategory(token, "Mercado", "300");
        Number transporte = createCategory(token, "Transporte", "null");

        createTransaction(token, salario, "INCOME", "1500", "2026-12-05");
        createTransaction(token, mercado, "EXPENSE", "400", "2026-12-06");
        createTransaction(token, mercado, "EXPENSE", "20", "2026-12-07");
        createTransaction(token, transporte, "EXPENSE", "210", "2026-12-08");

        mockMvc.perform(get("/dashboard").param("month", "2026-12").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value("2026-12"))
                .andExpect(jsonPath("$.totalIncome").value(1500.00))
                .andExpect(jsonPath("$.totalExpense").value(630.00))
                .andExpect(jsonPath("$.balance").value(870.00))
                .andExpect(jsonPath("$.expensesByCategory.length()").value(2))
                .andExpect(jsonPath("$.expensesByCategory[0].name").value("Mercado"))
                .andExpect(jsonPath("$.expensesByCategory[0].total").value(420.00))
                .andExpect(jsonPath("$.expensesByCategory[0].monthlyLimit").value(300.00))
                .andExpect(jsonPath("$.expensesByCategory[0].overLimit").value(true))
                .andExpect(jsonPath("$.expensesByCategory[1].name").value("Transporte"))
                .andExpect(jsonPath("$.expensesByCategory[1].overLimit").value(false))
                .andExpect(jsonPath("$.recentTransactions.length()").value(4))
                .andExpect(jsonPath("$.recentTransactions[0].date").value("2026-12-08"));
    }

    @Test
    void recentTransactionsAreLimitedToFive() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        Number mercado = createCategory(token, "Mercado", "null");

        for (int day = 1; day <= 7; day++) {
            createTransaction(token, mercado, "EXPENSE", "1", "2026-12-0" + day);
        }

        mockMvc.perform(get("/dashboard").param("month", "2026-12").header("Authorization", token))
                .andExpect(jsonPath("$.recentTransactions.length()").value(5))
                .andExpect(jsonPath("$.recentTransactions[0].date").value("2026-12-07"));
    }

    @Test
    void dashboardEmptyMonthReturnsZeros() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(get("/dashboard").param("month", "2026-12").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0))
                .andExpect(jsonPath("$.totalExpense").value(0))
                .andExpect(jsonPath("$.balance").value(0))
                .andExpect(jsonPath("$.expensesByCategory.length()").value(0))
                .andExpect(jsonPath("$.recentTransactions.length()").value(0));
    }

    @Test
    void dashboardIgnoresOtherMonthsAndUsers() throws Exception {
        String pedro = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");
        String ana = TestAuth.registerAndGetToken(mockMvc, "ana@x.com");
        Number mercadoPedro = createCategory(pedro, "Mercado", "null");
        Number mercadoAna = createCategory(ana, "Mercado", "null");

        createTransaction(pedro, mercadoPedro, "EXPENSE", "100", "2026-12-10");
        createTransaction(pedro, mercadoPedro, "EXPENSE", "999", "2026-11-30");
        createTransaction(ana, mercadoAna, "EXPENSE", "555", "2026-12-10");

        mockMvc.perform(get("/dashboard").param("month", "2026-12").header("Authorization", pedro))
                .andExpect(jsonPath("$.totalExpense").value(100.00))
                .andExpect(jsonPath("$.balance").value(-100.00));
    }
}
