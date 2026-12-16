package com.adobe.aem.guides.demo.core.dto;

import java.util.Collections;
import java.util.List;

public class ProductSearchResult {
    private final List<ProductDTO> products;
    private final int totalResults;   // total matches BEFORE paging

    public ProductSearchResult(List<ProductDTO> products, int totalResults) {
        this.products = Collections.unmodifiableList(products);
        this.totalResults = totalResults;
    }
    public List<ProductDTO> getProducts() { return products; }
    public int getTotalResults() { return totalResults; }
}