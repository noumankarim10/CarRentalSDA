"""Generates NoumanKarim_A5_CRFMS_Report.pdf. Edit MEMBERS / REPO / VIDEO then run: python docs/make_report.py"""
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle
from reportlab.lib import colors

MEMBERS = [("Nouman Karim", "25P-0653", "BCS-3A"), ("[TODO] member 2", "[TODO]", "[TODO]"), ("[TODO] member 3", "[TODO]", "[TODO]")]
REPO = "[TODO] https://github.com/<user>/crfms"
VIDEO = "[TODO] https://drive.google.com/... (anyone with the link)"

s = getSampleStyleSheet()
doc = SimpleDocTemplate("NoumanKarim_A5_CRFMS_Report.pdf", pagesize=A4, leftMargin=50, rightMargin=50, topMargin=50, bottomMargin=50)
E = [Paragraph("DriveEasy Rentals - CRFMS", s["Title"]), Paragraph("Software Design & Analysis - Assignment 5", s["Heading3"]), Spacer(1, 10)]
E.append(Paragraph("Group members", s["Heading2"]))
t = Table([["Name", "Roll number", "Section"]] + [list(m) for m in MEMBERS], colWidths=[220, 120, 100])
t.setStyle(TableStyle([("GRID", (0, 0), (-1, -1), .5, colors.grey), ("BACKGROUND", (0, 0), (-1, 0), colors.lightgrey)]))
E += [t, Spacer(1, 12), Paragraph("Links", s["Heading2"]), Paragraph(f"GitHub repository: {REPO}", s["Normal"]), Paragraph(f"Demo video (&lt; 5 min): {VIDEO}", s["Normal"]), Spacer(1, 12)]
E.append(Paragraph("Modules explained in the video", s["Heading2"]))
mods = [
 ("1. Booking module (BookingService)", "Creates a booking inside one transaction. The vehicle row is locked with a pessimistic write lock (VehicleRepository.findByIdForUpdate), then the service checks, in order: customer not blacklisted, self-drive eligibility (21+, licence valid through the return date, CNIC + licence approved), vehicle not under maintenance, and no overlapping CONFIRMED/ACTIVE booking (date-overlap query). Only then is the booking saved, the 50% deposit recorded (simulated payment) and the vehicle status refreshed. Two concurrent requests for the same car are serialised, so double booking is impossible."),
 ("2. Billing module (BillingService + service/billing)", "Applies the Strategy pattern: ChargeCalculator is an interface and each billing rule (rent, driver, late fine, fuel shortfall, extra mileage, damage, different-branch fee) is its own @Component producing a Charge subclass (RentCharge, LateFine, ...). BillingService just runs every calculator, stores the lines, totals them and deducts the deposit. New rules need no change to existing code (Open/Closed). Rates come from BillingProperties (application.yml)."),
 ("3. Security module (JwtUtil, JwtAuthFilter, AuthService)", "Stateless JWT with 15-minute access tokens (unique jti) and rotating refresh tokens. Logout puts the jti on a server-side deny-list table and revokes refresh tokens, so a stolen token stops working immediately. Roles are Spring authorities enforced with @PreAuthorize; 401 / 403 / 400 are returned as consistent JSON by GlobalExceptionHandler."),
 ("4. Fleet status & maintenance (VehicleStatusService, MaintenanceService)", "Vehicle status is derived, never typed in: MAINTENANCE (service in progress) > RENTED (active booking) > BOOKED (confirmed booking) > AVAILABLE. It is recalculated after every booking, pickup, return and maintenance change and by a one-minute scheduler, which also raises pickup/return/late/maintenance notifications."),
]
for h, b in mods:
    E += [Paragraph(h, s["Heading3"]), Paragraph(b, s["Normal"]), Spacer(1, 6)]
doc.build(E)
print("written")
