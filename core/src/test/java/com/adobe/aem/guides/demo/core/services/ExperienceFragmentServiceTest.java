package com.adobe.aem.guides.demo.core.services;

import static org.junit.jupiter.api.Assertions.*;

import com.adobe.aem.guides.demo.core.dto.PromotionDTO;
import com.adobe.aem.guides.demo.core.services.impl.ExperienceFragmentServiceImpl;
import io.wcm.testing.mock.aem.junit5.AemContext;
import io.wcm.testing.mock.aem.junit5.AemContextExtension;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(AemContextExtension.class)
class ExperienceFragmentServiceTest {

    private static final String XF = "/content/experience-fragments/ecommerce/summer-sale";
    private static final String TYPE = "<your-app>/components/promotion";
    private final AemContext context = new AemContext();
    private ExperienceFragmentService service;

    @BeforeEach
    void setUp() {
        service = context.registerInjectActivateService(new ExperienceFragmentServiceImpl());
        context.create().page(XF);
        context.create().page(XF + "/master", "/conf/xf-template", Map.of("cq:xfVariantType", "web"));
        context.create().resource(XF + "/master/jcr:content/root/promotion",
            "sling:resourceType", TYPE, "promotionTitle", "Summer Sale", "ctaText", "Shop now");
        context.create().page(XF + "/empty", "/conf/xf-template", Map.of("cq:xfVariantType", "web"));
        context.create().page("/content/experience-fragments/ecommerce/normal-page");
    }

    @Test
    void validVariationReturnsPromotion() {
        Optional<PromotionDTO> p = service.getPromotion(context.resourceResolver(), XF + "/master");
        assertTrue(p.isPresent());
        assertEquals("Summer Sale", p.get().getTitle());
        assertEquals("", p.get().getDescription());   // absent property -> default
    }

    @Test void missingVariation() {
        assertFalse(service.getPromotion(context.resourceResolver(), XF + "/mobile").isPresent());
    }
    @Test void pathOutsideRoot() {
        assertFalse(service.getPromotion(context.resourceResolver(), "/content/we-retail").isPresent());
    }
    @Test void pageThatIsNotAnXf() {
        assertFalse(service.getPromotion(context.resourceResolver(),
            "/content/experience-fragments/ecommerce/normal-page").isPresent());
    }
    @Test void variationWithoutComponent() {
        assertFalse(service.getPromotion(context.resourceResolver(), XF + "/empty").isPresent());
    }
}