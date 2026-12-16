package com.adobe.aem.guides.demo.core.services;

import static org.junit.jupiter.api.Assertions.*;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.impl.ProductContentFragmentServiceImpl;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AemContextExtension.class)
class ProductContentFragmentServiceTest {

    private static final String ROOT = "/content/dam/ecommerce/products/";
    private final AemContext context = new AemContext();
    private ProductContentFragmentService service;

    @BeforeEach
    void setUp() {
        service = context.registerInjectActivateService(new ProductContentFragmentServiceImpl());
        context.create().contentFragmentStructured(ROOT + "iphone-17", Map.of(
            "productId", "PROD101", "title", "iPhone 17 Pro", "price", "129999",
            "description", "Flagship", "category", "Smartphones"));
        context.create().contentFragmentStructured(ROOT + "no-title", Map.of("productId", "PROD500"));
        context.create().asset(ROOT + "photo.png", 10, 10, "image/png");   // a normal asset
    }

    @Test
    void validFragmentIsMapped() {
        Optional<ProductDTO> p = service.getProduct(context.resourceResolver(), ROOT + "iphone-17");
        assertTrue(p.isPresent());
        assertEquals("iPhone 17 Pro", p.get().getProductName());
        assertEquals(129999L, p.get().getProductPrice());
    }

    @Test void missingPathIsEmpty() {
        assertFalse(service.getProduct(context.resourceResolver(), ROOT + "nope").isPresent());
    }
    @Test void pathOutsideRootIsEmpty() {
        assertFalse(service.getProduct(context.resourceResolver(), "/content/dam/other/x").isPresent());
        assertFalse(service.getProduct(context.resourceResolver(), null).isPresent());
    }
    @Test void nonFragmentAssetIsEmpty() {
        assertFalse(service.getProduct(context.resourceResolver(), ROOT + "photo.png").isPresent());
    }
    @Test void missingRequiredElementIsEmpty() {
        assertFalse(service.getProduct(context.resourceResolver(), ROOT + "no-title").isPresent());
    }
}