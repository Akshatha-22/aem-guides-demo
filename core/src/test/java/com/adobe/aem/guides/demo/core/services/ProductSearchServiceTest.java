package com.adobe.aem.guides.demo.core.services;

import static org.junit.jupiter.api.Assertions.*;

import com.adobe.aem.guides.demo.core.dto.ProductSearchCriteria;
import com.adobe.aem.guides.demo.core.dto.ProductSearchResult;
import com.adobe.aem.guides.demo.core.services.impl.ProductContentFragmentServiceImpl;
import com.adobe.aem.guides.demo.core.services.impl.ProductSearchServiceImpl;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AemContextExtension.class)
class ProductSearchServiceTest {

    private static final String ROOT = "/content/dam/ecommerce/products/";
    private final AemContext context = new AemContext();
    private ProductSearchService service;

    @BeforeEach
    void setUp() {
        context.registerInjectActivateService(new ProductContentFragmentServiceImpl());
        service = context.registerInjectActivateService(new ProductSearchServiceImpl());
        cf("iphone-17", "PROD101", "iPhone 17 Pro", "129999", "Smartphones");
        cf("budget-phone", "PROD102", "Budget Phone", "15000", "Smartphones");
        cf("laptop", "PROD201", "Pro Laptop", "85000", "Laptops");
        context.create().contentFragmentStructured(ROOT + "no-price",
            Map.of("productId", "PROD300", "title", "No Price", "category", "Smartphones"));
    }

    private void cf(String name, String id, String title, String price, String category) {
        context.create().contentFragmentStructured(ROOT + name,
            Map.of("productId", id, "title", title, "price", price, "category", category));
    }

    @Test
    void matchesCategoryAndPriceRange() {
        ProductSearchResult r = service.search(context.resourceResolver(),
            ProductSearchCriteria.of("Smartphones", "50000", "150000", null, null));
        assertEquals(1, r.getTotalResults());
        assertEquals("PROD101", r.getProducts().get(0).getProductId());
    }

    @Test
    void noResults() {
        ProductSearchResult r = service.search(context.resourceResolver(),
            ProductSearchCriteria.of("Audio", "0", "1000", null, null));
        assertEquals(0, r.getTotalResults());
    }

    @Test
    void invalidRangeIsRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> ProductSearchCriteria.of("Smartphones", "150000", "50000", null, null));
        assertThrows(IllegalArgumentException.class,
            () -> ProductSearchCriteria.of("Smartphones", "abc", "50000", null, null));
        assertThrows(IllegalArgumentException.class,
            () -> ProductSearchCriteria.of("Smartphones", "-5", "50000", null, null));
    }

    @Test
    void fragmentWithoutPriceIsExcluded() {
        ProductSearchResult r = service.search(context.resourceResolver(),
            ProductSearchCriteria.of("Smartphones", null, null, null, null));
        assertEquals(2, r.getTotalResults());   // PROD300 has no price
    }

    @Test
    void paginationLimitsPageButKeepsTotal() {
        ProductSearchResult r = service.search(context.resourceResolver(),
            ProductSearchCriteria.of("", null, null, "0", "1"));
        assertEquals(1, r.getProducts().size());
        assertEquals(3, r.getTotalResults());
    }

    @Test
    void findByIdAndKeyword() {
        assertTrue(service.findById(context.resourceResolver(), "prod201").isPresent());
        assertEquals(1, service.searchByKeyword(context.resourceResolver(), "iphone", 10).size());
    }
}