package com.driveeasy.crfms.service.billing;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.*;
import java.time.*;
import java.util.Optional;

@Component @Order(3) @RequiredArgsConstructor
public class LateFineCalculator implements ChargeCalculator {
    private final BillingProperties props;
    @Override public Optional<Charge> calculate(BillingContext c) {
        long minutesLate = Duration.between(c.booking().getEndDate(), c.returnedAt()).toMinutes();
        if (minutesLate <= 0) return Optional.empty();
        long hoursLate = (minutesLate + 59) / 60;                       // every started hour counts
        return Optional.of(new LateFine(c.booking(), BigDecimal.valueOf(hoursLate), props.getLateFinePerHour()));
    }
}
