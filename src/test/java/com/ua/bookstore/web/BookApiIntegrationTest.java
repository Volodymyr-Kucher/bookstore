package com.ua.bookstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Наскрізний інтеграційний тест API (@SpringBootTest + MockMvc) без моків.
 * Кожен тест очищає сховище перед стартом і сам готує потрібні дані.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private long givenBook(String title, String author, BigDecimal price, String genre) throws Exception {
        BookRequest request = new BookRequest(
                title, author, price, 2024, genre, "/covers/test.jpg", "Тестовий опис"
        );
        String body = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void getAll_returnsCreatedBooks() throws Exception {
        givenBook("Кобзар", "Тарас Шевченко", new BigDecimal("250.00"), "Поезія");
        givenBook("Місто", "Валер'ян Підмогильний", new BigDecimal("220.00"), "Проза");

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAll_whenEmpty_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void filterByGenre_returnsMatchingBooksIgnoreCase() throws Exception {
        givenBook("Кобзар", "Тарас Шевченко", new BigDecimal("250.00"), "Поезія");
        givenBook("Місто", "Валер'ян Підмогильний", new BigDecimal("220.00"), "Проза");

        mockMvc.perform(get("/api/books").param("genre", "поезія"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Кобзар"));
    }

    @Test
    void getById_missing_returns404WithErrorBody() throws Exception {
        mockMvc.perform(get("/api/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Книгу з id=9999 не знайдено"));
    }

    @Test
    void create_invalid_returns400ThroughRealValidation() throws Exception {
        String invalidJson = """
                { "title": "", "author": "", "price": -5 }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void createThenUpdateThenDelete_fullCrudCycle() throws Exception {
        long id = givenBook("Нова книга", "Автор", new BigDecimal("199.00"), "Проза");

        mockMvc.perform(get("/api/books/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Нова книга"));

        BookRequest updateRequest = new BookRequest(
                "Оновлена книга", "Автор", new BigDecimal("299.00"),
                2025, "Фантастика", "/covers/updated.jpg", "Оновлений опис"
        );
        mockMvc.perform(put("/api/books/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Оновлена книга"))
                .andExpect(jsonPath("$.genre").value("Фантастика"));

        mockMvc.perform(delete("/api/books/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/" + id))
                .andExpect(status().isNotFound());
    }
}
