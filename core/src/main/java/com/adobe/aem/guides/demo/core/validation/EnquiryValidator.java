package com.adobe.aem.guides.demo.core.validation;

import com.adobe.aem.guides.demo.core.dto.EnquiryRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;

public final class EnquiryValidator {

    private static final Pattern NAME = Pattern.compile("^[\\p{L} .'\\-]{2,100}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PRODUCT_ID = Pattern.compile("^PROD\\d{3,8}$");

    private EnquiryValidator() { }

    /** Returns field -> error message. Empty map = valid. */
    public static Map<String, String> validate(EnquiryRequest r) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (r == null) {
            errors.put("body", "Request body is required");
            return errors;
        }
        String name = StringUtils.trimToEmpty(r.getCustomerName());
        String email = StringUtils.trimToEmpty(r.getEmail());
        String productId = StringUtils.trimToEmpty(r.getProductId());
        String message = StringUtils.trimToEmpty(r.getMessage());

        if (!NAME.matcher(name).matches()) {
            errors.put("customerName", "Name is required (2-100 letters)");
        }
        if (email.length() > 254 || !EMAIL.matcher(email).matches()) {
            errors.put("email", "A valid email address is required");
        }
        if (!PRODUCT_ID.matcher(productId).matches()) {
            errors.put("productId", "A valid product id is required");
        }
        if (message.length() < 10 || message.length() > 1000) {
            errors.put("message", "Message must be 10-1000 characters");
        }
        return errors;
    }
}
