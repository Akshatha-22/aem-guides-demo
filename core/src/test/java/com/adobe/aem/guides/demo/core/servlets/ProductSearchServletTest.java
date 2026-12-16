package com.adobe.aem.guides.demo.core.servlets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.ProductSearchService;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith({AemContextExtension.class, MockitoExtension.class})
class ProductSearchServletTest {

    private final AemContext context = new AemContext();
    @Mock private ProductSearchService searchService;
    private ProductSearchServlet servlet;

    @BeforeEach
    void setUp() {
        context.registerService(ProductSearchService.class, searchService);
        servlet = context.registerInjectActivateService(new ProductSearchServlet());
    }

    private void get(String keyword) throws Exception {
        if (keyword != null) {
            context.request().setParameterMap(Map.of("keyword", keyword));
        }
        servlet.doGet(context.request(), context.response());
    }

    @Test
    void validKeywordReturnsProducts() throws Exception {
        when(searchService.searchByKeyword(any(), eq("iPhone"), anyInt())).thenReturn(List.of(
            new ProductDTO("PROD101", "iPhone 17 Pro", 129999L, "", "Smartphones", "/x")));
        get("  iPhone ");                                     // also proves trimming
        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getContentType().startsWith("application/json"));
        String json = context.response().getOutputAsString();
        assertTrue(json.contains("\"totalResults\":1"));
        assertTrue(json.contains("iPhone 17 Pro"));
    }

    @Test
    void missingKeywordIs400() throws Exception {
        get(null);
        assertEquals(400, context.response().getStatus());
        verifyNoInteractions(searchService);
    }

    @Test
    void invalidKeywordIs400() throws Exception {
        get("<script>");
        assertEquals(400, context.response().getStatus());
    }

    @Test
    void noMatchesIs200WithZero() throws Exception {
        when(searchService.searchByKeyword(any(), anyString(), anyInt())).thenReturn(Collections.emptyList());
        get("Nokia");
        assertEquals(200, context.response().getStatus());
        assertTrue(context.response().getOutputAsString().contains("\"totalResults\":0"));
    }

    @Test
    void serviceFailureIs500() throws Exception {
        when(searchService.searchByKeyword(any(), anyString(), anyInt()))
            .thenThrow(new IllegalStateException("repo down"));
        get("iPhone");
        assertEquals(500, context.response().getStatus());
        assertFalse(context.response().getOutputAsString().contains("repo down"));
    }
}
