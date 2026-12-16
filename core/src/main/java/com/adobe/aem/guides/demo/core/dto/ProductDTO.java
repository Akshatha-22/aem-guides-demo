package com.adobe.aem.guides.demo.core.dto;

import java.util.Objects;

public class ProductDTO {
    private final String productId;
    private final String productName;
    private final Long productPrice;
    private final String productDescription;
    private final String productCategory;
    private final String path;

    public ProductDTO(String productId, String productName, Long productPrice,
                      String productDescription, String productCategory, String path) {
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.productDescription = productDescription;
        this.productCategory = productCategory;
        this.path = path;
    }

    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public Long getProductPrice() { return productPrice; }
    public String getProductDescription() { return productDescription; }
    public String getProductCategory() { return productCategory; }
    public String getPath() { return path; }

    @Override public boolean equals(Object o) {
        return o instanceof ProductDTO && Objects.equals(productId, ((ProductDTO) o).productId);
    }
    @Override public int hashCode() { return Objects.hashCode(productId); }
}