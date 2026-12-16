package com.adobe.aem.guides.demo.core.services.impl;

import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.adobe.aem.guides.demo.core.dto.PromotionDTO;
import com.adobe.aem.guides.demo.core.services.ExperienceFragmentService;
import java.util.Optional;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component(service = ExperienceFragmentService.class)
public class ExperienceFragmentServiceImpl implements ExperienceFragmentService {

    private static final Logger LOG = LoggerFactory.getLogger(ExperienceFragmentServiceImpl.class);
    static final String ALLOWED_ROOT = "/content/experience-fragments/ecommerce/";
    static final String PROMOTION_TYPE = "<your-app>/components/promotion";   // replace <your-app>
    private static final int MAX_DEPTH = 6;

    @Override
    public Optional<PromotionDTO> getPromotion(ResourceResolver resolver, String variationPath) {
        if (resolver == null || !StringUtils.startsWith(variationPath, ALLOWED_ROOT)
                || variationPath.contains("..")) {
            LOG.debug("Invalid XF path {}", variationPath);
            return Optional.empty();
        }
        PageManager pageManager = resolver.adaptTo(PageManager.class);
        Page variation = pageManager == null ? null : pageManager.getPage(variationPath);
        if (variation == null) {
            LOG.debug("XF variation not found {}", variationPath);
            return Optional.empty();
        }
        Resource content = variation.getContentResource();
        if (content == null || !content.getValueMap().containsKey("cq:xfVariantType")) {
            LOG.debug("{} is not an Experience Fragment variation", variationPath);
            return Optional.empty();
        }
        Resource promo = findByType(content, PROMOTION_TYPE, 0);
        if (promo == null) {
            LOG.debug("No promotion component in {}", variationPath);
            return Optional.empty();
        }
        ValueMap vm = promo.getValueMap();
        String title = vm.get("promotionTitle", StringUtils.EMPTY);
        if (StringUtils.isBlank(title)) {
            return Optional.empty();                 // title is the one required field
        }
        return Optional.of(new PromotionDTO(title,
            vm.get("promotionDescription", StringUtils.EMPTY),
            vm.get("ctaText", "Learn more"),
            vm.get("ctaLink", StringUtils.EMPTY)));
    }

    /** Depth-first search for the first child with the given resource type. */
    private Resource findByType(Resource parent, String type, int depth) {
        if (depth > MAX_DEPTH) {
            return null;
        }
        for (Resource child : parent.getChildren()) {
            if (child.isResourceType(type)) {
                return child;
            }
            Resource found = findByType(child, type, depth + 1);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}