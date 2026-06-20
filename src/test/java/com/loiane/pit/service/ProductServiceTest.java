package com.loiane.pit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.loiane.pit.model.Product;
import com.loiane.pit.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void findAllReturnsRepositoryResults() {
        Product product = new Product(1L, "Keyboard", 100.0, 5);
        when(repository.findAll()).thenReturn(List.of(product));

        List<Product> result = service.findAll();

        assertThat(result).containsExactly(product);
    }

    @Test
    void findByIdReturnsProductWhenPresent() {
        Product product = new Product(1L, "Keyboard", 100.0, 5);
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        assertThat(service.findById(1L)).isEqualTo(product);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createSavesValidProduct() {
        Product product = new Product(null, "Mouse", 50.0, 3);
        when(repository.save(product)).thenReturn(new Product(1L, "Mouse", 50.0, 3));

        Product saved = service.create(product);

        assertThat(saved.getId()).isEqualTo(1L);
    }

    @Test
    void createRejectsBlankName() {
        Product product = new Product(null, "  ", 50.0, 3);

        assertThatThrownBy(() -> service.create(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Name is required");
    }

    @Test
    void createRejectsNonPositivePrice() {
        Product product = new Product(null, "Mouse", 0.0, 3);

        assertThatThrownBy(() -> service.create(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Price must be positive");
    }

    @Test
    void createRejectsNegativeStock() {
        Product product = new Product(null, "Mouse", 50.0, -1);

        assertThatThrownBy(() -> service.create(product))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Stock cannot be negative");
    }

    @Test
    void applyDiscountComputesReducedPrice() {
        // 10% off 100 is 90: kills the MATH mutant that flips * to /
        assertThat(service.applyDiscount(100.0, 10.0)).isEqualTo(90.0);
    }

    @Test
    void applyDiscountWithZeroPercentReturnsSamePrice() {
        assertThat(service.applyDiscount(100.0, 0.0)).isEqualTo(100.0);
    }

    @Test
    void applyDiscountRejectsNegativePercent() {
        assertThatThrownBy(() -> service.applyDiscount(100.0, -1.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void applyDiscountRejectsPercentAboveHundred() {
        assertThatThrownBy(() -> service.applyDiscount(100.0, 101.0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void bulkDiscountRatesAtEachTierBoundary() {
        // Assert exactly at each boundary to kill CONDITIONALS_BOUNDARY mutants
        assertThat(service.bulkDiscountRate(9)).isEqualTo(0.0);
        assertThat(service.bulkDiscountRate(10)).isEqualTo(0.05);
        assertThat(service.bulkDiscountRate(49)).isEqualTo(0.05);
        assertThat(service.bulkDiscountRate(50)).isEqualTo(0.10);
        assertThat(service.bulkDiscountRate(99)).isEqualTo(0.10);
        assertThat(service.bulkDiscountRate(100)).isEqualTo(0.20);
    }

    @Test
    void bulkDiscountRejectsNegativeQuantity() {
        assertThatThrownBy(() -> service.bulkDiscountRate(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isInStockReflectsQuantity() {
        assertThat(service.isInStock(new Product(1L, "Mouse", 50.0, 1))).isTrue();
        assertThat(service.isInStock(new Product(1L, "Mouse", 50.0, 0))).isFalse();
    }
}
