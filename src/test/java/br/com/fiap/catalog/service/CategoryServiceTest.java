package br.com.fiap.catalog.service;

import br.com.fiap.catalog.domain.Category;
import br.com.fiap.catalog.dto.CategoryDTO;
import br.com.fiap.catalog.exception.BusinessException;
import br.com.fiap.catalog.exception.NotFoundException;
import br.com.fiap.catalog.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void create_shouldSave_whenNameUnique() {
        when(categoryRepository.findByNameIgnoreCase("Books")).thenReturn(Optional.empty());
        when(categoryRepository.save(ArgumentMatchers.any(Category.class)))
                .thenAnswer(inv -> {
                    Category c = inv.getArgument(0);
                    return new Category(1L, c.getName());
                });

        CategoryDTO created = categoryService.create(new CategoryDTO(null, "Books"));

        assertNotNull(created.getId());
        assertEquals("Books", created.getName());
    }

    @Test
    void create_shouldThrow_whenNameExists() {
        when(categoryRepository.findByNameIgnoreCase("Books"))
                .thenReturn(Optional.of(new Category(1L, "Books")));
        assertThrows(BusinessException.class, () -> categoryService.create(new CategoryDTO(null, "Books")));
    }

    @Test
    void findAll_shouldReturnList() {
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(1L, "A"), new Category(2L, "B")));
        List<CategoryDTO> list = categoryService.findAll();
        assertEquals(2, list.size());
    }

    @Test
    void findById_shouldReturn_whenExists() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category(1L, "A")));
        CategoryDTO dto = categoryService.findById(1L);
        assertEquals(1L, dto.getId());
    }

    @Test
    void findById_shouldThrow_whenNotFound() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> categoryService.findById(1L));
    }

    @Test
    void update_shouldChangeName_whenValid() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category(1L, "Old")));
        when(categoryRepository.findByNameIgnoreCase("New")).thenReturn(Optional.empty());
        when(categoryRepository.save(ArgumentMatchers.any(Category.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        CategoryDTO dto = categoryService.update(1L, new CategoryDTO(null, "New"));
        assertEquals("New", dto.getName());
    }

    @Test
    void delete_shouldRemove_whenExists() {
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(new Category(1L, "X")));
        categoryService.delete(1L);
        verify(categoryRepository, times(1)).delete(ArgumentMatchers.any(Category.class));
    }
}


