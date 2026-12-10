package com.adobe.aem.guides.demo.core.models;

import static org.junit.jupiter.api.Assertions.*;

import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import org.apache.sling.api.resource.Resource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AemContextExtension.class)
class ProductListModelTest {

    private final AemContext context = new AemContext();
    private int componentCounter = 0;

    @BeforeEach
    void setUp() {
        context.addModelsForClasses(ProductDetailsModel.class, ProductListModel.class);
        // JSON "products" node ends up at /content/ecommerce/products
        context.load().json("/com/adobe/aem/guides/demo/core/models/ProductListModelTest.json", "/content/ecommerce");
        context.create().resource("/content/ecommerce/empty-folder");
    }

    private ProductListModel listFor(String rootPath) {
        // unique path per call, so one test can call listFor() more than once
        String path = "/content/page/jcr:content/list" + (componentCounter++);
        Resource component = rootPath == null
            ? context.create().resource(path)
            : context.create().resource(path, "productRootPath", rootPath);
        return component.adaptTo(ProductListModel.class);
    }

    @Test
    void populatedFolderReturnsOnlyValidProducts() {
        ProductListModel m = listFor("/content/ecommerce/products");
        // laptop and phone are valid; broken-product has no productId, so it is skipped
        assertEquals(2, m.getProducts().size());
    }

    @Test
    void defaultPathIsUsedWhenNotConfigured() {
        assertEquals(ProductListModel.DEFAULT_ROOT, listFor(null).getProductRootPath());
    }

    @Test
    void emptyFolderReturnsEmptyList() {
        assertTrue(listFor("/content/ecommerce/empty-folder").isEmpty());
    }

    @Test
    void missingPathReturnsEmptyList() {
        assertTrue(listFor("/content/ecommerce/does-not-exist").isEmpty());
    }

    @Test
    void pathOutsideAllowedRootIsRejected() {
        assertTrue(listFor("/apps").isEmpty());
        assertTrue(listFor("/content/ecommerce/../../apps").isEmpty());
    }
}