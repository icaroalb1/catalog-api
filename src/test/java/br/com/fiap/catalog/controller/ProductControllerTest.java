package br.com.fiap.catalog.controller;

import br.com.fiap.catalog.dto.ProductDTO;
import br.com.fiap.catalog.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @Test
    void getAll_shouldReturnOk() throws Exception {
        Page<ProductDTO> page = new PageImpl<>(List.of(new ProductDTO(1L, "P1", new BigDecimal("1.00"), 2L)));
        when(productService.findAll(null, 0, 10)).thenReturn(page);
        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("P1"));
    }

    @Test
    void create_shouldReturnCreated() throws Exception {
        ProductDTO input = new ProductDTO(null, "P2", new BigDecimal("2.00"), 3L);
        ProductDTO output = new ProductDTO(10L, "P2", new BigDecimal("2.00"), 3L);
        when(productService.create(org.mockito.ArgumentMatchers.any(ProductDTO.class))).thenReturn(output);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(10L));
    }
}


