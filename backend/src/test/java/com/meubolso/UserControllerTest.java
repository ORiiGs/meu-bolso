package com.meubolso;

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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAndUpdateName() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(get("/users/me").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("pedro@x.com"));

        mockMvc.perform(put("/users/me")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Pedro Henrique"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pedro Henrique"));

        mockMvc.perform(get("/users/me").header("Authorization", token))
                .andExpect(jsonPath("$.name").value("Pedro Henrique"));

        mockMvc.perform(put("/users/me")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "  "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePasswordWrongCurrentReturns400() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(put("/users/me/password")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword": "errada", "newPassword": "novaSenha1"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Senha atual incorreta"));
    }

    @Test
    void changePasswordThenLoginWithNew() throws Exception {
        String token = TestAuth.registerAndGetToken(mockMvc, "pedro@x.com");

        mockMvc.perform(put("/users/me/password")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword": "senha123", "newPassword": "novaSenha1"}
                                """))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "pedro@x.com", "password": "novaSenha1"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": "pedro@x.com", "password": "senha123"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
