package com.driveeasy.crfms.service;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class VerificationService {
    private final DocumentRepository docs;
    private final CustomerRepository customers;
    private final FileStorageService files;
    private final NotificationService notifications;

    public boolean isVerified(Long customerId) {
        return docs.existsByCustomerIdAndTypeAndStatus(customerId, Document.Type.CNIC, Document.Status.APPROVED)
            && docs.existsByCustomerIdAndTypeAndStatus(customerId, Document.Type.LICENSE, Document.Status.APPROVED);
    }

    /** Server-side self-drive rules: 21+, licence valid through the return date, documents approved, not blacklisted. */
    public void assertSelfDriveEligible(Customer c, LocalDate pickupDate, LocalDate returnDate) {
        if (c.isBlacklisted()) throw new BadRequestException("This customer is blacklisted and cannot rent");
        if (c.ageOn(pickupDate) < 21) throw new BadRequestException("Customers under 21 cannot rent a self-drive vehicle. Please book with a driver.");
        if (!c.licenseValidOn(returnDate)) throw new BadRequestException("Driving licence is expired (or expires before the return date): self-drive rental is not allowed");
        if (!isVerified(c.getId())) throw new BadRequestException("CNIC and driving licence must be uploaded and approved by branch staff before a self-drive rental");
    }

    @Transactional
    public DocumentDto upload(Long customerId, Document.Type type, MultipartFile file, String licenseNumber, LocalDate licenseExpiry) {
        Customer c = customers.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        Document d = new Document();
        d.setCustomer(c); d.setType(type);
        d.setFilePath(files.store(file, "documents"));
        d.setOriginalName(file.getOriginalFilename());
        if (type == Document.Type.LICENSE) {
            if (licenseNumber != null && !licenseNumber.isBlank()) c.setLicenseNumber(licenseNumber);
            if (licenseExpiry != null) c.setLicenseExpiry(licenseExpiry);
            customers.save(c);
        }
        Document saved = docs.save(d);
        notifications.sendToRole(Role.STAFF, "VERIFICATION", c.getFullName() + " uploaded a " + type + " for verification.", null);
        return DocumentDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<DocumentDto> pending() { return docs.findByStatusOrderByUploadedAtAsc(Document.Status.PENDING).stream().map(DocumentDto::from).toList(); }

    @Transactional(readOnly = true)
    public List<DocumentDto> mine(Long customerId) { return docs.findByCustomerIdOrderByUploadedAtDesc(customerId).stream().map(DocumentDto::from).toList(); }

    @Transactional
    public DocumentDto review(Long docId, boolean approve, String note, AppPrincipal staff) {
        Document d = docs.findById(docId).orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        if (d.getStatus() != Document.Status.PENDING) throw new BadRequestException("Document was already reviewed");
        d.setStatus(approve ? Document.Status.APPROVED : Document.Status.REJECTED);
        d.setReviewNote(note); d.setReviewedBy(staff.getFullName());
        docs.save(d);
        notifications.send(d.getCustomer(), "VERIFICATION", "Your " + d.getType() + " was " + (approve ? "approved" : "rejected")
                + (note != null && !note.isBlank() ? ": " + note : "."));
        return DocumentDto.from(d);
    }

    @Transactional
    public void blacklist(BlacklistRequest r) {
        Customer c = customers.findById(r.customerId()).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        c.setBlacklisted(r.blacklisted());
        c.setBlacklistReason(r.blacklisted() ? r.reason() : null);
        customers.save(c);
        notifications.send(c, "ACCOUNT", r.blacklisted() ? "Your account has been blacklisted. Contact a branch." : "Your account blacklist was lifted.");
    }

    @Transactional(readOnly = true)
    public List<CustomerVerificationDto> customers() {
        LocalDate today = LocalDate.now();
        return customers.findAll().stream().map(c -> {
            String cnic = status(c.getId(), Document.Type.CNIC);
            String lic = status(c.getId(), Document.Type.LICENSE);
            return new CustomerVerificationDto(c.getId(), c.getFullName(), c.getEmail(), c.getDateOfBirth(), c.ageOn(today),
                    c.getLicenseNumber(), c.getLicenseExpiry(), !c.licenseValidOn(today), c.isBlacklisted(), c.getBlacklistReason(),
                    cnic, lic, isVerified(c.getId()));
        }).toList();
    }

    private String status(Long customerId, Document.Type t) {
        if (docs.existsByCustomerIdAndTypeAndStatus(customerId, t, Document.Status.APPROVED)) return "APPROVED";
        if (docs.existsByCustomerIdAndTypeAndStatus(customerId, t, Document.Status.PENDING)) return "PENDING";
        if (docs.existsByCustomerIdAndTypeAndStatus(customerId, t, Document.Status.REJECTED)) return "REJECTED";
        return "NONE";
    }
}
