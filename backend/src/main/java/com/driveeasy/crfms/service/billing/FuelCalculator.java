package com.driveeasy.crfms.service.billing;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.*;
import java.time.*;
import java.util.Optional;

@Component @Order(4) @RequiredArgsConstructor
public class FuelCalculator implements ChargeCalculator {
    private final BillingProperties props;
    @Override public Optional<Charge> calculate(BillingContext c) {
        int shortfall = c.pickup().getFuelPercent() - c.ret().getFuelPercent();
        if (shortfall <= 0) return Optional.empty();
        BigDecimal tenths = BigDecimal.valueOf(shortfall).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);   // (pickup% - return%) / 10
        return Optional.of(new FuelCharge(c.booking(), tenths, props.getFuelPerTenPercent()));
    }
}
