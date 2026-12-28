package com.sosmoch.schadenflow.claim.assignment;


import com.sosmoch.schadenflow.agent.Specialization;
import com.sosmoch.schadenflow.insuredclient.enums.ProductType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
class ClaimSpecializationMapper {
    private static final Map<String, Specialization> BY_PRODUCT_TYPE = Map.of(
            "MOTOR",     Specialization.MOTOR_VEHICLE,
            "HEALTH",    Specialization.HEALTH_AND_ACCIDENT,
            "ACCIDENT",  Specialization.HEALTH_AND_ACCIDENT,
            "HOME",      Specialization.PROPERTY_AND_HOUSEHOLD,
            "LIABILITY", Specialization.COMMERCIAL_AND_LIABILITY,
            "LIFE",      Specialization.LIFE_AND_PENSIONS,
            "TRAVEL",    Specialization.TRAVEL_AND_LEISURE);

    Set<Specialization> acceptableFor(ProductType productType) {
        Specialization mapped = BY_PRODUCT_TYPE.get(productType.name());
        if (mapped == null) {
            log.warn("No specialization mapped for product type {}; only ALL agents are eligible", productType);
            return EnumSet.of(Specialization.ALL);
        }
        return EnumSet.of(mapped, Specialization.ALL);
    }
}
