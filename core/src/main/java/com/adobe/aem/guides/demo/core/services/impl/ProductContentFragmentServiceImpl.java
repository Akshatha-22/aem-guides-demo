package com.adobe.aem.guides.demo.core.services.impl;

import com.adobe.cq.dam.cfm.ContentElement;
import com.adobe.cq.dam.cfm.ContentFragment;
import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.ProductContentFragmentService;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = ProductContentFragmentService.class)
public class ProductContentFragmentServiceImpl implements ProductContentFragmentService {

    private static final Logger LOG = LoggerFactory.getLogger(ProductContentFragmentServiceImpl.class);
    static final String ALLOWED_ROOT = "/content/dam/ecommerce/products/";

    @Override
    public Optional<ProductDTO> getProduct(ResourceResolver resolver, String fragmentPath) {
        if (resolver == null || !isValidPath(fragmentPath)) {
            LOG.debug("Invalid fragment path: {}", fragmentPath);
            return Optional.empty();
        }
        Resource resource = resolver.getResource(fragmentPath);
        if (resource == null) {
            LOG.debug("Fragment not found: {}", fragmentPath);
            return Optional.empty();
        }
        return toProduct(resource);
    }

    @Override
    public Optional<ProductDTO> toProduct(Resource resource) {
        ContentFragment cf = resource.adaptTo(ContentFragment.class);
        if (cf == null) {
            LOG.debug("Not a content fragment: {}", resource.getPath());
            return Optional.empty();
        }
        String id = text(cf, "productId");
        String title = text(cf, "title");
        if (StringUtils.isAnyBlank(id, title)) {
            LOG.debug("Fragment {} lacks productId or title", resource.getPath());
            return Optional.empty();
        }
        return Optional.of(new ProductDTO(id, title, number(cf, "price"),
                text(cf, "description"), text(cf, "category"), resource.getPath()));
    }

    static boolean isValidPath(String path) {
        return StringUtils.startsWith(path, ALLOWED_ROOT) && !path.contains("..");
    }

    private static String text(ContentFragment cf, String name) {
        if (!cf.hasElement(name)) {
            return StringUtils.EMPTY;
        }
        ContentElement el = cf.getElement(name);
        return el == null ? StringUtils.EMPTY : StringUtils.trimToEmpty(el.getContent());
    }

    private static Long number(ContentFragment cf, String name) {
        String raw = text(cf, name);
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return (long) Double.parseDouble(raw);   // handles "129999" and "129999.0"
        } catch (NumberFormatException e) {
            LOG.debug("Element {} is not a number: {}", name, raw);
            return null;
        }
    }
}