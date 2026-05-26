package com.apiTraining.demo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// SETUP: @SpringBootTest loads the full application context (controller + filter + repository).
// MockMvc simulates HTTP requests without starting a real server — no curl required.
@SpringBootTest
class BookControllerTest {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    // SETUP: This test is already passing. Run `mvn test` to confirm the application
    // context starts and MockMvc is wired before adding your own tests below.
    @Test
    void applicationContextLoads() {
        assertThat(mockMvc).isNotNull();
    }

    // TODO 8.1: Write a test that requests GET /api/v1/books/999 (a book that does not exist)
    // and asserts that the response status is 404.
    // Hint: use mockMvc.perform(get("/api/v1/books/999")).andExpect(status().isNotFound())

    // TODO 8.2: Write a test that sends POST /api/v1/books WITHOUT the X-API-Key header
    // and asserts that the response status is 401.
    // Hint: use mockMvc.perform(post("/api/v1/books")
    //           .contentType(MediaType.APPLICATION_JSON)
    //           .content("{\"title\":\"Test\",\"author\":\"Author\",\"genre\":\"fiction\"}"))
    //       .andExpect(status().isUnauthorized())

    // TODO 8.3: Write a test that sends GET /api/v1/books and asserts the response status is 200.
    // Hint: use mockMvc.perform(get("/api/v1/books")).andExpect(status().isOk())
}
