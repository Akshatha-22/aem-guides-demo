package com.adobe.aem.guides.demo.core.servlets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.ProductSearchService;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class ProductDetailsServletTest {

    private final AemContext context = new AemContext();
    @Mock private ProductSearchService searchService;
    private ProductDetailsServlet servlet;

    @BeforeEach
    void setUp() {
        context.registerService(ProductSearchService.class, searchService);
        servlet = context.registerInjectActivateService(new ProductDetailsServlet());
    }

    private int get(String id) throws Exception {
        context.request().setParameterMap(Map.of("id", id));
        servlet.doGet(context.request(), context.response());
        return context.response().getStatus();
    }

    @Test void success() throws Exception {
        when(searchService.findById(any(), eq("PROD101"))).thenReturn(Optional.of(
            new ProductDTO("PROD101", "iPhone 17 Pro", 129999L, "", "Smartphones", "/x")));
        assertEquals(200, get("prod101"));                       // lower case is normalised
        assertTrue(context.response().getOutputAsString().contains("\"productId\":\"PROD101\""));
    }
    @Test void blankIdIs400() throws Exception { assertEquals(400, get("  ")); }
    @Test void malformedIdIs400() throws Exception {
        assertEquals(400, get("PROD1' OR 1=1"));
        verifyNoInteractions(searchService);
    }
    @Test void notFoundIs404() throws Exception {
        when(searchService.findById(any(), anyString())).thenReturn(Optional.empty());
        assertEquals(404, get("PROD999"));
    }
    @Test void serviceExceptionIs500() throws Exception {
        when(searchService.findById(any(), anyString())).thenThrow(new RuntimeException("boom"));
        assertEquals(500, get("PROD101"));
    }
}
