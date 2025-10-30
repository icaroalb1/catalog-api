package br.com.fiap.catalog.service;

import br.com.fiap.catalog.domain.Category;
import br.com.fiap.catalog.domain.Product;
import br.com.fiap.catalog.dto.ProductDTO;
import br.com.fiap.catalog.exception.BusinessException;
import br.com.fiap.catalog.exception.NotFoundException;
import br.com.fiap.catalog.repository.CategoryRepository;
import br.com.fiap.catalog.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_shouldSave_whenValid() {
        Category cat = new Category(1L, "Books");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.save(ArgumentMatchers.any(Product.class)))
                .thenAnswer(inv -> {
                    Product p = inv.getArgument(0);
                    return new Product(1L, p.getName(), p.getPrice(), p.getCategory());
                });

        ProductDTO created = productService.create(new ProductDTO(null, "Book A", new BigDecimal("10.00"), 1L));
        assertNotNull(created.getId());
        assertEquals(1L, created.getCategoryId());
    }

    @Test
    void create_shouldThrow_whenNegativePrice() {
        assertThrows(BusinessException.class, () ->
                productService.create(new ProductDTO(null, "Bad", new BigDecimal("-1.00"), 1L)));
    }

    @Test
    void findAll_shouldReturnPage_allProducts() {
        Page<Product> page = new PageImpl<>(List.of(new Product(1L, "A", new BigDecimal("1.00"), new Category(1L, "C"))));
        when(productRepository.findAll(PageRequest.of(0, 10))).thenReturn(page);
        Page<ProductDTO> result = productService.findAll(null, 0, 10);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> productService.findById(1L));
    }
}


