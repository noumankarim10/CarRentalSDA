package com.driveeasy.crfms.service;

import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.entity.Booking;
import com.driveeasy.crfms.exception.BadRequestException;
import com.driveeasy.crfms.repository.BookingRepository;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

/** CSV / PDF exports (reports and printable invoices). */
@Service @RequiredArgsConstructor
public class ReportService {
    public record Report(byte[] data, String contentType, String filename) { }

    private final BookingRepository bookings;

    @Transactional(readOnly = true)
    public Report revenuePerBranch(String format) {
        List<List<String>> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        long count = 0;
        for (Object[] r : bookings.revenuePerBranch(Booking.Status.COMPLETED)) {
            BigDecimal amount = DashboardService.bd(r[1]);
            total = total.add(amount); count += ((Number) r[2]).longValue();
            rows.add(List.of(String.valueOf(r[0]), String.valueOf(r[2]), amount.setScale(2).toPlainString()));
        }
        rows.add(List.of("TOTAL", String.valueOf(count), total.setScale(2).toPlainString()));
        List<String> header = List.of("Branch", "Completed rentals", "Revenue (Rs)");
        String base = "revenue-per-branch-" + LocalDate.now();
        return switch (format == null ? "csv" : format.toLowerCase()) {
            case "csv" -> new Report(csv(header, rows), "text/csv", base + ".csv");
            case "pdf" -> new Report(pdf("Revenue per branch - " + LocalDate.now(), header, rows, List.of()), "application/pdf", base + ".pdf");
            default -> throw new BadRequestException("format must be csv or pdf");
        };
    }

    public byte[] invoicePdf(InvoiceDto inv) {
        List<List<String>> rows = new ArrayList<>();
        for (InvoiceLine l : inv.lines()) rows.add(List.of(l.label(), l.description() == null ? "" : l.description(),
                l.quantity().stripTrailingZeros().toPlainString(), l.unitPrice().toPlainString(), l.amount().toPlainString()));
        List<String> foot = List.of(
                "Invoice " + inv.invoiceNumber() + "  |  Booking #" + inv.bookingId() + "  |  " + inv.customerName(),
                "Vehicle: " + inv.vehicle() + " (" + inv.plateNumber() + ")  |  " + inv.startDate() + " to " + inv.endDate(),
                "Total: Rs " + inv.total().toPlainString(),
                "Deposit paid: Rs " + inv.depositPaid().toPlainString(),
                inv.refund() ? "Refund due: Rs " + inv.refundDue().toPlainString() : "Balance due: Rs " + inv.balanceDue().toPlainString());
        return pdf("Invoice " + inv.invoiceNumber(), List.of("Item", "Description", "Qty", "Unit (Rs)", "Amount (Rs)"), rows, foot);
    }

    private byte[] csv(List<String> header, List<List<String>> rows) {
        StringBuilder sb = new StringBuilder(String.join(",", header)).append("\n");
        for (List<String> r : rows) sb.append(String.join(",", r.stream().map(s -> "\"" + s.replace("\"", "\"\"") + "\"").toList())).append("\n");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private byte[] pdf(String title, List<String> header, List<List<String>> rows, List<String> footer) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            com.lowagie.text.Document doc = new com.lowagie.text.Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font bold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font normal = FontFactory.getFont(FontFactory.HELVETICA, 10);
            doc.add(new Paragraph("DriveEasy Rentals", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
            doc.add(new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA, 12)));
            doc.add(new Paragraph(" "));
            PdfPTable t = new PdfPTable(header.size());
            t.setWidthPercentage(100);
            for (String h : header) t.addCell(new Phrase(h, bold));
            for (List<String> r : rows) for (String c : r) t.addCell(new Phrase(c, normal));
            doc.add(t);
            doc.add(new Paragraph(" "));
            for (String f : footer) doc.add(new Paragraph(f, bold));
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Could not generate PDF", e);
        }
    }
}
