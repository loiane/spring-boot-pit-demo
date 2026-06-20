package com.loiane.pit.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;
import com.loiane.pit.model.Product;
import com.loiane.pit.service.ProductService;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService service;

    @Test
    void findAllReturnsProducts() throws Exception {
        when(service.findAll()).thenReturn(List.of(new Product(1L, "Keyboard", 100.0, 5)));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Keyboard"))
                .andExpect(jsonPath("$[0].price").value(100.0));
    }

    @Test
    void findByIdReturnsProduct() throws Exception {
        when(service.findById(1L)).thenReturn(new Product(1L, "Keyboard", 100.0, 5));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    void createReturnsCreatedStatus() throws Exception {
        Product input = new Product(null, "Mouse", 50.0, 3);
        when(service.create(any(Product.class)))
                .thenReturn(new Product(1L, "Mouse", 50.0, 3));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void discountedPriceAppliesDiscount() throws Exception {
        when(service.findById(1L)).thenReturn(new Product(1L, "Keyboard", 100.0, 5));
        when(service.applyDiscount(100.0, 10.0)).thenReturn(90.0);

        mockMvc.perform(get("/api/products/1/discounted-price")
                        .param("discountPercent", "10.0"))
                .andExpect(status().isOk())
                .andExpect(content().string("90.0"));
    }
}
