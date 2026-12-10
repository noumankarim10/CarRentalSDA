package com.driveeasy.crfms.service;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackRepository feedback;
    private final ComplaintRepository complaints;
    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final NotificationService notifications;

    @Transactional
    public FeedbackDto rate(Long customerId, FeedbackRequest r) {
        Booking b = bookings.findById(r.bookingId()).filter(x -> x.getCustomer().getId().equals(customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (b.getStatus() != Booking.Status.COMPLETED) throw new BadRequestException("You can rate a rental after it has been returned");
        if (feedback.existsByBookingId(b.getId())) throw new ConflictException("You already rated this rental");
        Feedback f = new Feedback();
        f.setBooking(b); f.setCustomer(b.getCustomer()); f.setRating(r.rating()); f.setComment(r.comment());
        return FeedbackDto.from(feedback.save(f));
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> all() { return feedback.findAllByOrderByCreatedAtDesc().stream().map(FeedbackDto::from).toList(); }

    @Transactional
    public ComplaintDto file(Long customerId, ComplaintRequest r) {
        Customer c = customers.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Complaint k = new Complaint();
        k.setCustomer(c); k.setSubject(r.subject()); k.setDescription(r.description());
        if (r.bookingId() != null) {
            k.setBooking(bookings.findById(r.bookingId()).filter(b -> b.getCustomer().getId().equals(customerId))
                    .orElseThrow(() -> new ResourceNotFoundException("Booking not found")));
        }
        complaints.save(k);                                   // status starts OPEN
        notifications.sendToRole(Role.STAFF, "COMPLAINT", "New complaint from " + c.getFullName() + ": " + k.getSubject(), "COMPLAINT:" + k.getId());
        return ComplaintDto.from(k);
    }

    @Transactional(readOnly = true)
    public List<ComplaintDto> list(AppPrincipal who) {
        List<Complaint> list = who.getRole() == Role.CUSTOMER ? complaints.findByCustomerIdOrderByCreatedAtDesc(who.getId()) : complaints.findAllByOrderByCreatedAtDesc();
        return list.stream().map(ComplaintDto::from).toList();
    }

    /** OPEN -> RESOLVED */
    @Transactional
    public ComplaintDto resolve(Long id, String resolution, AppPrincipal staff) {
        Complaint k = complaints.findById(id).orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        if (k.getStatus() == Complaint.Status.RESOLVED) throw new BadRequestException("Complaint is already resolved");
        k.setStatus(Complaint.Status.RESOLVED); k.setResolution(resolution); k.setResolvedBy(staff.getFullName()); k.setResolvedAt(LocalDateTime.now());
        complaints.save(k);
        notifications.send(k.getCustomer(), "COMPLAINT", "Your complaint \"" + k.getSubject() + "\" was resolved: " + resolution);
        return ComplaintDto.from(k);
    }
}
