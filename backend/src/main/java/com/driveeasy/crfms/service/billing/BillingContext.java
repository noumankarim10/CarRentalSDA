package com.driveeasy.crfms.service.billing;

import com.driveeasy.crfms.entity.*;
import java.time.LocalDateTime;

/** Everything a charge calculator needs to price one completed rental. */
public record BillingContext(Booking booking, Inspection pickup, Inspection ret, LocalDateTime returnedAt,
                             Branch actualReturnBranch, long days) { }
