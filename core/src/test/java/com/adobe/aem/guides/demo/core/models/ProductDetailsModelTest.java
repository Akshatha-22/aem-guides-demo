package com.adobe.aem.guides.demo.core.models;

import static org.junit.jupiter.api.Assertions.*;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AemContextExtension.class)
class ProductDetailsModelTest {

    private final AemContext context = new AemContext();

    @BeforeEach
    void setUp() {
        context.addModelsForClasses(ProductDetailsModel.class);
        context.load().json("/com/adobe/aem/guides/demo/core/models/ProductDetailsModelTest.json",
                    "/content/ecommerce/products");
    }

    private ProductDetailsModel adapt(String name) {
        Resource r = context.resourceResolver().getResource("/content/ecommerce/products/" + name);
        assertNotNull(r, "test resource missing");
        return r.adaptTo(ProductDetailsModel.class);
    }

    @Test
    void adaptsAllProperties() {
        ProductDetailsModel m = adapt("iphone-17-pro");
        assertNotNull(m);
        assertEquals("PROD101", m.getProductId());
        assertEquals("iPhone 17 Pro", m.getProductName());
        assertEquals(129999L, m.getProductPrice());
        assertEquals("Smartphones", m.getProductCategory());
        assertTrue(m.isValid());
    }

    @Test
    void missingPropertiesGetSafeDefaults() {
        ProductDetailsModel m = adapt("empty-product");
        assertNotNull(m);                       // OPTIONAL strategy: still adapts
        assertEquals("", m.getProductName());
        assertEquals("Uncategorized", m.getProductCategory());
        assertNull(m.getProductPrice());
        assertFalse(m.isValid());
    }

    @Test
    void wrongTypeBecomesNull() {
        assertNull(adapt("bad-price").getProductPrice());
    }

    @Test
    void nonExistingResourceIsNull() {
        assertNull(context.resourceResolver().getResource("/content/ecommerce/products/nope"));
    }
}
