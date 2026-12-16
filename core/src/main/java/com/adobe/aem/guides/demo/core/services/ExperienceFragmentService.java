package com.adobe.aem.guides.demo.core.services;

import com.adobe.aem.guides.demo.core.dto.PromotionDTO;
import java.util.Optional;
import org.apache.sling.api.resource.ResourceResolver;

public interface ExperienceFragmentService {
    Optional<PromotionDTO> getPromotion(ResourceResolver resolver, String variationPath);
}
