package com.driveeasy.crfms.service.billing;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.*;
import java.time.*;
import java.util.Optional;

@Component @Order(5) @RequiredArgsConstructor
public class MileageCalculator implements ChargeCalculator {
    private final BillingProperties props;
    @Override public Optional<Charge> calculate(BillingContext c) {
        long driven = (long) c.ret().getOdometerKm() - c.pickup().getOdometerKm();
        long extra = driven - (long) props.getFreeKmPerDay() * c.days();     // 200 km/day free
        if (extra <= 0) return Optional.empty();
        return Optional.of(new MileageCharge(c.booking(), BigDecimal.valueOf(extra), props.getExtraKmRate()));
    }
}
