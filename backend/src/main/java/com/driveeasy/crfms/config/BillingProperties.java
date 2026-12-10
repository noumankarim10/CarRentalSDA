package com.driveeasy.crfms.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

/** Billing rules (Rs). Defaults match the assignment; override under "billing:" in application.yml. */
@Component @ConfigurationProperties(prefix = "billing") @Getter @Setter
public class BillingProperties {
    private BigDecimal driverPerDay = new BigDecimal("1500");
    private BigDecimal lateFinePerHour = new BigDecimal("200");
    private BigDecimal fuelPerTenPercent = new BigDecimal("280");
    private BigDecimal extraKmRate = new BigDecimal("25");
    private int freeKmPerDay = 200;
    private BigDecimal damageFlat = new BigDecimal("5000");
    private BigDecimal differentBranchFee = new BigDecimal("2000");
    private BigDecimal depositRate = new BigDecimal("0.5");
}
