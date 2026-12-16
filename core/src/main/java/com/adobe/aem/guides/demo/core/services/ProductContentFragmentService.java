package com.adobe.aem.guides.demo.core.services;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import java.util.Optional;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;

public interface ProductContentFragmentService {

    /** Reads a product CF by path. Empty if the path is invalid, missing or not a product fragment. */
    Optional<ProductDTO> getProduct(ResourceResolver resolver, String fragmentPath);

    /** Maps an already-resolved resource. Empty if it is not a valid product fragment. */
    Optional<ProductDTO> toProduct(Resource resource);
}