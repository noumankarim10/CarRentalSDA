package com.driveeasy.crfms.service.billing;

import com.driveeasy.crfms.entity.Charge;
import java.util.Optional;

/**
 * Strategy interface (Open/Closed + Single Responsibility): one implementation per billing rule.
 * A new rule = a new @Component; BillingService is never modified.
 */
public interface ChargeCalculator {
    Optional<Charge> calculate(BillingContext ctx);
}
