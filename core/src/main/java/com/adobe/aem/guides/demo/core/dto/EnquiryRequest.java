package com.adobe.aem.guides.demo.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)   // extra fields are ignored, not an error
public class EnquiryRequest {
    private String customerName;
    private String email;
    private String productId;
    private String message;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String v) { this.customerName = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getProductId() { return productId; }
    public void setProductId(String v) { this.productId = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { this.message = v; }

    @Override public String toString() {          // never prints personal data
        return "EnquiryRequest[productId=" + productId + "]";
    }
}
