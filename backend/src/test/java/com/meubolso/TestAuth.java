package com.meubolso;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

public final class TestAuth {

    private TestAuth() {
    }

    public static String registerAndGetToken(MockMvc mockMvc, String email) throws Exception {
        String body = """
                {"name": "Pedro", "email": "%s", "password": "senha123"}
                """.formatted(email);

        String response = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return "Bearer " + JsonPath.read(response, "$.token");
    }
}
