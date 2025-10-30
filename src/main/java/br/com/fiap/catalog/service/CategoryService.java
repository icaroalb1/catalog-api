package br.com.fiap.catalog.service;

import br.com.fiap.catalog.domain.Category;
import br.com.fiap.catalog.dto.CategoryDTO;
import br.com.fiap.catalog.exception.BusinessException;
import br.com.fiap.catalog.exception.NotFoundException;
import br.com.fiap.catalog.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public CategoryDTO create(CategoryDTO dto) {
        categoryRepository.findByNameIgnoreCase(dto.getName()).ifPresent(c -> {
            throw new BusinessException("Category name already exists");
        });
        Category entity = new Category(null, dto.getName());
        entity = categoryRepository.save(entity);
        return new CategoryDTO(entity.getId(), entity.getName());
    }

    @Transactional(readOnly = true)
    public List<CategoryDTO> findAll() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDTO(c.getId(), c.getName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryDTO findById(Long id) {
        Category entity = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        return new CategoryDTO(entity.getId(), entity.getName());
    }

    @Transactional
    public CategoryDTO update(Long id, CategoryDTO dto) {
        Category entity = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        categoryRepository.findByNameIgnoreCase(dto.getName())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> { throw new BusinessException("Category name already exists"); });
        entity.setName(dto.getName());
        entity = categoryRepository.save(entity);
        return new CategoryDTO(entity.getId(), entity.getName());
    }

    @Transactional
    public void delete(Long id) {
        Category entity = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
        categoryRepository.delete(entity);
    }
}


