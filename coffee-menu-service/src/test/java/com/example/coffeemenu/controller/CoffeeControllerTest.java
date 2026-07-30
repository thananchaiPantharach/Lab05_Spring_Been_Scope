package com.example.coffeemenu.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CoffeeControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Test
        void getAllReturnsSeedCoffees() throws Exception {
                mockMvc.perform(get("/coffees"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].name").value("Espresso"))
                                .andExpect(jsonPath("$[1].name").value("Latte"));
        }

        @Test
        void getByIdReturns200WhenFound() throws Exception {
                mockMvc.perform(get("/coffees/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.name").value("Espresso"))
                                .andExpect(jsonPath("$.price").value(45.0));
        }

        @Test
        void getByIdReturns404WhenNotFound() throws Exception {
                mockMvc.perform(get("/coffees/9999"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.status").value(404));
        }

        @Test
        void postCreatesNewCoffee() throws Exception {
                String body = "{\"name\":\"Cappuccino\",\"price\":60.0}";

                mockMvc.perform(post("/coffees")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.name").value("Cappuccino"))
                                .andExpect(jsonPath("$.id").exists());

                mockMvc.perform(get("/coffees"))
                                .andExpect(jsonPath("$.length()").value(3));
        }

        @Test
        void putUpdatesExistingCoffee() throws Exception {
                String body = "{\"name\":\"Latte\",\"price\":50.0}";

                mockMvc.perform(put("/coffees/2")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.price").value(50.0));
        }

        @Test
        void putReturns404WhenNotFound() throws Exception {
                String body = "{\"name\":\"Ghost\",\"price\":1.0}";

                mockMvc.perform(put("/coffees/9999")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                                .andExpect(status().isNotFound());
        }

        @Test
        void deleteRemovesCoffee() throws Exception {
                mockMvc.perform(delete("/coffees/1"))
                                .andExpect(status().isNoContent());

                mockMvc.perform(get("/coffees/1"))
                                .andExpect(status().isNotFound());
        }

        @Test
        void searchByNameFindsPartialCaseInsensitiveMatch() throws Exception {
                mockMvc.perform(get("/coffees/search").param("name", "lat"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].name").value("Latte"));
        }
}
