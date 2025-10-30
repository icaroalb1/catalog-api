package br.com.fiap.catalog.service;

import br.com.fiap.catalog.domain.Category;
import br.com.fiap.catalog.domain.Product;
import br.com.fiap.catalog.dto.ProductDTO;
import br.com.fiap.catalog.exception.BusinessException;
import br.com.fiap.catalog.exception.NotFoundException;
import br.com.fiap.catalog.repository.CategoryRepository;
import br.com.fiap.catalog.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ProductDTO create(ProductDTO dto) {
        validatePrice(dto.getPrice());
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category not found"));
        Product entity = new Product(null, dto.getName(), dto.getPrice(), category);
        entity = productRepository.save(entity);
        return toDTO(entity);
    }

    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new NotFoundException("Category not found"));
            return productRepository.findByCategory(category, pageable).map(this::toDTO);
        }
        return productRepository.findAll(pageable).map(this::toDTO);
    }

    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        return toDTO(entity);
    }

    @Transactional
    public ProductDTO update(Long id, ProductDTO dto) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        validatePrice(dto.getPrice());
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category not found"));
        entity.setName(dto.getName());
        entity.setPrice(dto.getPrice());
        entity.setCategory(category);
        entity = productRepository.save(entity);
        return toDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        Product entity = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        productRepository.delete(entity);
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Price must be greater than or equal to 0");
        }
    }

    private ProductDTO toDTO(Product entity) {
        return new ProductDTO(entity.getId(), entity.getName(), entity.getPrice(), entity.getCategory().getId());
    }
}


