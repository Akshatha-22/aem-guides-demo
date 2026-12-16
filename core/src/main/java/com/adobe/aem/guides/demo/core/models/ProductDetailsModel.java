package com.adobe.aem.guides.demo.core.models;


import javax.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(
    adaptables = Resource.class,
    defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class ProductDetailsModel {

    @SlingObject
    private Resource resource;          // the node being adapted

    @ValueMapValue
    private String productName;

    @ValueMapValue
    private String productId;

    @ValueMapValue
    private Long productPrice;          // stored as Long in JCR

    @ValueMapValue
    private String productDescription;

    @ValueMapValue
    private String productCategory;

    @ValueMapValue
    private String productImage;

    @PostConstruct
    protected void init() {
        // Runs AFTER all fields are injected. Clean up values here.
        productName = StringUtils.trimToEmpty(productName);
        productId = StringUtils.trimToEmpty(productId);
        productDescription = StringUtils.defaultString(productDescription);
        productCategory = StringUtils.defaultIfBlank(productCategory, "Uncategorized");
        productImage = StringUtils.defaultString(productImage);
    }

    /** A product is usable only if it has an id and a name. */
    public boolean isValid() {
        return StringUtils.isNotBlank(productId) && StringUtils.isNotBlank(productName);
    }

    public String getProductName() { return productName; }
    public String getProductId() { return productId; }
    public Long getProductPrice() { return productPrice; }   // null = price not set
    public String getProductDescription() { return productDescription; }
    public String getProductCategory() { return productCategory; }
    public String getProductImage() { return productImage; }
    public String getPath() { return resource != null ? resource.getPath() : StringUtils.EMPTY; }
}