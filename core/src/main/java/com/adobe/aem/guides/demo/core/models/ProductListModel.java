package com.adobe.aem.guides.demo.core.models;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.models.annotations.Default;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Model(adaptables = Resource.class,
       defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class ProductListModel {

    private static final Logger LOG = LoggerFactory.getLogger(ProductListModel.class);
    static final String DEFAULT_ROOT = "/content/ecommerce/products";
    static final String ALLOWED_PREFIX = "/content/ecommerce/";

    @SlingObject
    private ResourceResolver resourceResolver;   // the CALLER's resolver - never close it

    @ValueMapValue
    @Default(values = DEFAULT_ROOT)
    private String productRootPath;

    private List<ProductDetailsModel> products = Collections.emptyList();

    @PostConstruct
    protected void init() {
        if (!isAllowed(productRootPath)) {
            LOG.warn("Rejected product root path {}", productRootPath);
            return;                                   // empty list
        }
        Resource root = resourceResolver.getResource(productRootPath);
        if (root == null) {
            LOG.debug("Product root {} not found", productRootPath);
            return;
        }
        List<ProductDetailsModel> result = new ArrayList<>();
        for (Resource child : root.getChildren()) {
            if ("jcr:content".equals(child.getName())) {
                continue;                              // skip folder metadata
            }
            ProductDetailsModel product = child.adaptTo(ProductDetailsModel.class);
            if (product != null && product.isValid()) {
                result.add(product);
            } else {
                LOG.debug("Skipping invalid product {}", child.getPath());
            }
        }
        products = Collections.unmodifiableList(result);
    }

    private boolean isAllowed(String path) {
        return StringUtils.startsWith(path, ALLOWED_PREFIX) && !path.contains("..");
    }

    public List<ProductDetailsModel> getProducts() { return products; }
    public boolean isEmpty() { return products.isEmpty(); }
    public String getProductRootPath() { return productRootPath; }
}