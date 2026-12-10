package com.driveeasy.crfms.service.billing;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.*;
import java.time.*;
import java.util.Optional;

@Component @Order(7) @RequiredArgsConstructor
public class BranchFeeCalculator implements ChargeCalculator {
    private final BillingProperties props;
    @Override public Optional<Charge> calculate(BillingContext c) {
        if (c.actualReturnBranch().getId().equals(c.booking().getPickupBranch().getId())) return Optional.empty();
        return Optional.of(new BranchFee(c.booking(), BigDecimal.ONE, props.getDifferentBranchFee()));
    }
}
