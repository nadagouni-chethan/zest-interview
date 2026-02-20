package com.zest.productapi.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zest.productapi.dto.request.AuthRequest;
import com.zest.productapi.dto.request.ProductRequest;
import com.zest.productapi.dto.request.RegisterRequest;
import com.zest.productapi.entity.Role;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String adminToken;
    private static Long createdProductId;

    @Test
    @Order(1)
    void registerAdmin_ShouldSucceed() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin_test");
        request.setPassword("password123");
        request.setRole(Role.ADMIN);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        adminToken = objectMapper.readTree(response).path("data").path("accessToken").asText();
    }

    @Test
    @Order(2)
    void createProduct_WithAdminRole_ShouldSucceed() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setProductName("Integration Test Product");

        MvcResult result = mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.productName").value("Integration Test Product"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        createdProductId = objectMapper.readTree(response).path("data").path("id").asLong();
    }

    @Test
    @Order(3)
    void getAllProducts_ShouldReturnPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @Order(4)
    void getProductById_ShouldReturnProduct() throws Exception {
        mockMvc.perform(get("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(createdProductId));
    }

    @Test
    @Order(5)
    void updateProduct_ShouldSucceed() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setProductName("Updated Product Name");

        mockMvc.perform(put("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productName").value("Updated Product Name"));
    }

    @Test
    @Order(6)
    void createProduct_WithoutAuth_ShouldReturn403() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setProductName("Unauthorized Product");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(7)
    void createProduct_WithInvalidData_ShouldReturn400() throws Exception {
        ProductRequest request = new ProductRequest();
        request.setProductName(""); // blank name

        mockMvc.perform(post("/api/v1/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(8)
    void deleteProduct_ShouldSucceed() throws Exception {
        mockMvc.perform(delete("/api/v1/products/" + createdProductId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
