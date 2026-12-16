package com.adobe.aem.guides.demo.core.servlets;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.ProductSearchService;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/ecommerce/product-details")
@ServiceDescription("Ecommerce - Product Details Servlet")
public class ProductDetailsServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(ProductDetailsServlet.class);
    static final Pattern PRODUCT_ID = Pattern.compile("^PROD\\d{3,8}$");

    @Reference
    private transient ProductSearchService searchService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        String id = StringUtils.upperCase(StringUtils.trimToEmpty(request.getParameter("id")), Locale.ROOT);
        if (id.isEmpty()) {
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST,
                JsonResponses.error("Parameter 'id' is required"));
            return;
        }
        if (!PRODUCT_ID.matcher(id).matches()) {
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST,
                JsonResponses.error("Invalid product id format"));
            return;
        }
        try {
            Optional<ProductDTO> product = searchService.findById(request.getResourceResolver(), id);
            if (!product.isPresent()) {
                JsonResponses.write(response, HttpServletResponse.SC_NOT_FOUND,
                    JsonResponses.error("Product not found"));
                return;
            }
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", "success");
            body.put("product", product.get());
            JsonResponses.write(response, HttpServletResponse.SC_OK, body);
        } catch (RuntimeException e) {
            LOG.error("Product lookup failed for id {}", id, e);   // id is not sensitive
            JsonResponses.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                JsonResponses.error("Could not load product. Please try again later."));
        }
    }
}