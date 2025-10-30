package br.com.fiap.catalog.repository;

import br.com.fiap.catalog.domain.Category;
import br.com.fiap.catalog.domain.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.testcontainers.containers.PostgreSQLContainer;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@EnabledIfSystemProperty(named = "testcontainers.enabled", matches = "true")
class ProductRepositoryTest {

    @DynamicPropertySource
    static void registerProps(DynamicPropertyRegistry registry) {
        PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
        postgres.start();
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void save_and_findByCategory_shouldWork() {
        // Pula o teste se Docker não estiver disponível (ambiente local sem Docker)
        Assumptions.assumeTrue(org.testcontainers.DockerClientFactory.instance().isDockerAvailable(),
                "Docker não está disponível; pulando teste de JPA com Testcontainers");
        Category cat = categoryRepository.save(new Category(null, "Eletronics"));
        Product p = productRepository.save(new Product(null, "Headphone", new BigDecimal("99.90"), cat));
        assertThat(p.getId()).isNotNull();
        assertThat(productRepository.findByCategory(cat, org.springframework.data.domain.PageRequest.of(0, 10)).getTotalElements())
                .isEqualTo(1);
    }
}


