package br.com.fiap.catalog.controller;

import br.com.fiap.catalog.dto.CategoryDTO;
import br.com.fiap.catalog.service.CategoryService;
import br.com.fiap.catalog.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CategoryController.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CategoryService categoryService;

    @MockBean
    private ProductService productService;

    @Test
    void getAll_shouldReturnOk() throws Exception {
        when(categoryService.findAll()).thenReturn(List.of(new CategoryDTO(1L, "Books")));
        mockMvc.perform(get("/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Books"));
    }

    @Test
    void create_shouldReturnCreated() throws Exception {
        CategoryDTO input = new CategoryDTO(null, "Games");
        CategoryDTO output = new CategoryDTO(10L, "Games");
        when(categoryService.create(org.mockito.ArgumentMatchers.any(CategoryDTO.class))).thenReturn(output);

        mockMvc.perform(post("/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(10L));
    }
}


