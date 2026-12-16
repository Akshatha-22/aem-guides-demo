package com.adobe.aem.guides.demo.core.services;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.dto.ProductSearchCriteria;
import com.adobe.aem.guides.demo.core.dto.ProductSearchResult;
import java.util.List;
import java.util.Optional;
import org.apache.sling.api.resource.ResourceResolver;

public interface ProductSearchService {
    ProductSearchResult search(ResourceResolver resolver, ProductSearchCriteria criteria);
    List<ProductDTO> searchByKeyword(ResourceResolver resolver, String keyword, int limit);
    Optional<ProductDTO> findById(ResourceResolver resolver, String productId);
}