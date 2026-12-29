package com.adobe.aem.guides.demo.core.servlets;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.adobe.aem.guides.demo.core.dto.EnquiryRequest;
import com.adobe.aem.guides.demo.core.services.EnquiryException;
import com.adobe.aem.guides.demo.core.services.EnquiryService;
import com.adobe.aem.guides.demo.core.validation.EnquiryValidator;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.servlet.Servlet;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/ecommerce/product-enquiry")
@ServiceDescription("Ecommerce - Product Enquiry Servlet")
public class ProductEnquiryServlet extends SlingAllMethodsServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger LOG = LoggerFactory.getLogger(ProductEnquiryServlet.class);
    static final int MAX_BODY_BYTES = 10_000;

    @Reference
    private transient EnquiryService enquiryService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        if (!StringUtils.startsWith(request.getContentType(), "application/json")) {
            JsonResponses.write(response, 415, JsonResponses.error("Content-Type must be application/json"));
            return;
        }
        if (request.getContentLength() > MAX_BODY_BYTES) {
            JsonResponses.write(response, 413, JsonResponses.error("Request too large"));
            return;
        }
        EnquiryRequest enquiry;
        try {
            enquiry = JsonResponses.MAPPER.readValue(request.getReader(), EnquiryRequest.class);
        } catch (JsonProcessingException e) {
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST,
                JsonResponses.error("Malformed JSON"));
            return;
        }
        Map<String, String> errors = EnquiryValidator.validate(enquiry);
        if (!errors.isEmpty()) {
            Map<String, Object> body = JsonResponses.error("Validation failed");
            body.put("errors", errors);
            JsonResponses.write(response, HttpServletResponse.SC_BAD_REQUEST, body);
            return;
        }
        try {
            String referenceId = enquiryService.submit(enquiry);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("status", "success");
            body.put("referenceId", referenceId);
            body.put("message", "Thank you. Our team will contact you soon.");
            JsonResponses.write(response, HttpServletResponse.SC_OK, body);
        } catch (EnquiryException e) {
            LOG.error("Enquiry submission failed for product {}", enquiry.getProductId(), e);
            JsonResponses.write(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                JsonResponses.error("We could not submit your enquiry. Please try again later."));
        } catch (RuntimeException e) {
            LOG.error("Unexpected enquiry error", e);
            JsonResponses.write(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                JsonResponses.error("Unexpected error"));
        }
    }
}
