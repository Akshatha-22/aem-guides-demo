package com.adobe.aem.guides.demo.core.servlets;

import com.adobe.aem.guides.demo.core.dto.ProductDTO;
import com.adobe.aem.guides.demo.core.services.ProductSearchService;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
@SlingServletPaths("/bin/ecommerce/product-search")
@ServiceDescription("Ecommerce - Product Search Servlet")
public class ProductSearchServlet extends SlingSafeMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(ProductSearchServlet.class);
    // letters, digits, space, dot, hyphen; 2–50 chars
    private static final Pattern KEYWORD = Pattern.compile("^[\\p{L}\\p{N} .\\-]{2,50}$");
    static final int MAX_RESULTS = 20;

    @Reference
    private transient ProductSearchService searchService;

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        String keyword = StringUtils.normalizeSpace(request.getParameter("keyword"));
        if (StringUtils.isBlank(keyword)) {
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST,
                JsonResponses.error("Parameter 'keyword' is required"));
            return;
        }
        if (!KEYWORD.matcher(keyword).matches()) {
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST,
                JsonResponses.error("Keyword must be 2-50 letters, digits, spaces, dots or hyphens"));
            return;
        }
        try {
            List<ProductDTO> products =
                searchService.searchByKeyword(request.getResourceResolver(), keyword, MAX_RESULTS);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", "success");
            body.put("totalResults", products.size());
            body.put("products", products);
            JsonResponses.write(response, HttpServletResponse.SC_OK, body);
        } catch (RuntimeException e) {
            LOG.error("Product search failed", e);   // full detail in the log only
            JsonResponses.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                JsonResponses.error("Search failed. Please try again later."));
        }
    }
}