package com.driveeasy.crfms.service;
import com.driveeasy.crfms.config.BillingProperties;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import com.driveeasy.crfms.service.billing.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.*;
import java.time.*;
import java.util.*;

/** Orchestrates billing: delegates each rule to the registered ChargeCalculators and builds the invoice. */
@Service @RequiredArgsConstructor
public class BillingService {
    private final BillingProperties props;
    private final List<ChargeCalculator> calculators;
    private final ChargeRepository charges;
    private final BookingRepository bookings;

    public long daysBetween(LocalDateTime start, LocalDateTime end) {
        long minutes = Duration.between(start, end).toMinutes();
        return Math.max(1, (long) Math.ceil(minutes / 1440.0));
    }
    public BigDecimal rent(BigDecimal dailyRate, long days) { return dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP); }
    public BigDecimal deposit(BigDecimal rent) { return rent.multiply(props.getDepositRate()).setScale(2, RoundingMode.HALF_UP); }

    public RatesDto rates() {
        return new RatesDto(props.getDriverPerDay(), props.getLateFinePerHour(), props.getFuelPerTenPercent(), props.getExtraKmRate(),
                props.getFreeKmPerDay(), props.getDamageFlat(), props.getDifferentBranchFee(), props.getDepositRate());
    }

    @Transactional
    public void finalizeBill(Booking b, Inspection pickup, Inspection ret, LocalDateTime returnedAt, Branch actualReturnBranch) {
        // Rent is charged for the days actually used, capped at the days booked. Returning early therefore
        // lowers the bill below the deposit and produces a refund; returning late is covered by the late fine.
        long bookedDays = daysBetween(b.getStartDate(), b.getEndDate());
        long usedDays = daysBetween(b.getPickedUpAt(), returnedAt);
        long days = Math.min(bookedDays, usedDays);
        BillingContext ctx = new BillingContext(b, pickup, ret, returnedAt, actualReturnBranch, days);
        List<Charge> lines = calculators.stream().map(c -> c.calculate(ctx)).flatMap(Optional::stream).toList();
        charges.saveAll(lines);
        BigDecimal total = lines.stream().map(Charge::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deposit = b.isDepositPaid() ? b.getDepositAmount() : BigDecimal.ZERO;
        b.setTotalBilled(total);
        b.setBalanceDue(total.subtract(deposit));       // deposit is deducted from the bill
        bookings.save(b);
    }

    @Transactional(readOnly = true)
    public InvoiceDto invoice(Booking b) {
        if (b.getStatus() != Booking.Status.COMPLETED) throw new BadRequestException("The invoice is available once the vehicle has been returned");
        List<InvoiceLine> lines = charges.findByBookingIdOrderByIdAsc(b.getId()).stream()
                .map(c -> new InvoiceLine(c.getLabel(), c.getDescription(), c.getQuantity(), c.getUnitPrice(), c.getAmount())).toList();
        BigDecimal total = lines.stream().map(InvoiceLine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal deposit = b.isDepositPaid() ? b.getDepositAmount() : BigDecimal.ZERO;
        BigDecimal diff = total.subtract(deposit);
        boolean refund = diff.signum() < 0;
        BigDecimal refundDue = refund ? diff.negate() : BigDecimal.ZERO;
        BigDecimal balanceDue = refund ? BigDecimal.ZERO : diff;
        return new InvoiceDto(b.getId(), String.format("INV-%06d", b.getId()), b.getReturnedAt(), b.getCustomer().getFullName(), b.getCustomer().getEmail(),
                b.getVehicle().label(), b.getVehicle().getPlateNumber(), b.getPickupBranch().getName(), b.getReturnBranch().getName(),
                b.getStartDate(), b.getEndDate(), b.getReturnedAt(), lines, total, deposit, refund, refundDue, balanceDue,
                refund ? "Refund due" : "Balance due");
    }
}
