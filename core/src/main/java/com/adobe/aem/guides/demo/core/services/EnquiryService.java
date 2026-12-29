package com.adobe.aem.guides.demo.core.services;

import com.adobe.aem.guides.demo.core.dto.EnquiryRequest;

public interface EnquiryService {
    /** Sends the enquiry to the approved backend. Returns a reference id. */
    String submit(EnquiryRequest request) throws EnquiryException;
}