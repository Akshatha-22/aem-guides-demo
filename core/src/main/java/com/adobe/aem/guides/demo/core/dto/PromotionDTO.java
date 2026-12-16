package com.adobe.aem.guides.demo.core.dto;

public class PromotionDTO {
    private final String title;
    private final String description;
    private final String ctaText;
    private final String ctaLink;

    public PromotionDTO(String title, String description, String ctaText, String ctaLink) {
        this.title = title; this.description = description;
        this.ctaText = ctaText; this.ctaLink = ctaLink;
    }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCtaText() { return ctaText; }
    public String getCtaLink() { return ctaLink; }
}
