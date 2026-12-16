package com.adobe.aem.guides.demo.core.services.impl;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.dto.ProductSearchCriteria;
import com.adobe.aem.guides.demo.core.dto.ProductSearchResult;
import com.adobe.aem.guides.demo.core.services.ProductContentFragmentService;
import com.adobe.aem.guides.demo.core.services.ProductSearchService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(service = ProductSearchService.class)
public class ProductSearchServiceImpl implements ProductSearchService {

    static final String PRODUCT_ROOT = "/content/dam/ecommerce/products";  // Task 9 moves this to config

    @Reference
    private ProductContentFragmentService cfService;

    @Override
    public ProductSearchResult search(ResourceResolver resolver, ProductSearchCriteria c) {
        List<ProductDTO> matches = loadAll(resolver).stream()
            .filter(p -> c.getCategory().isEmpty()
                         || c.getCategory().equalsIgnoreCase(p.getProductCategory()))
            .filter(p -> p.getProductPrice() != null)                // missing price = excluded
            .filter(p -> p.getProductPrice() >= c.getMinPrice()
                         && p.getProductPrice() <= c.getMaxPrice())
            .collect(Collectors.toList());
        List<ProductDTO> page = matches.stream()
            .skip(c.getOffset()).limit(c.getLimit()).collect(Collectors.toList());
        return new ProductSearchResult(page, matches.size());
    }

    @Override
    public List<ProductDTO> searchByKeyword(ResourceResolver resolver, String keyword, int limit) {
        String k = StringUtils.lowerCase(StringUtils.trimToEmpty(keyword), Locale.ROOT);
        if (k.isEmpty()) {
            return Collections.emptyList();
        }
        return loadAll(resolver).stream()
            .filter(p -> StringUtils.lowerCase(p.getProductName(), Locale.ROOT).contains(k)
                      || StringUtils.lowerCase(p.getProductDescription(), Locale.ROOT).contains(k))
            .limit(limit)
            .collect(Collectors.toList());
    }

    @Override
    public Optional<ProductDTO> findById(ResourceResolver resolver, String productId) {
        return loadAll(resolver).stream()
            .filter(p -> p.getProductId().equalsIgnoreCase(productId))
            .findFirst();
    }

    private List<ProductDTO> loadAll(ResourceResolver resolver) {
        Resource root = resolver.getResource(PRODUCT_ROOT);
        if (root == null) {
            return Collections.emptyList();
        }
        List<ProductDTO> all = new ArrayList<>();
        for (Resource child : root.getChildren()) {
            cfService.toProduct(child).ifPresent(all::add);   // skips folders, images, broken CFs
        }
        return all;
    }
}
