#!/usr/bin/env python3
"""End-to-end smoke test: login -> search -> book -> pickup -> return+bill -> dashboard -> driver -> feedback (+ guards).
Usage:  pip install requests ; python scripts/smoke_test.py [http://localhost:8080]
Needs the backend running on a freshly seeded database."""
import random, sys
from datetime import datetime, timedelta
import requests

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080").rstrip("/") + "/api"
passed = 0

def check(name, cond, extra=""):
    global passed
    if not cond:
        print(f"  FAIL  {name} {extra}")
        sys.exit(1)
    passed += 1
    print(f"  ok    {name}")

def iso(d): return d.strftime("%Y-%m-%dT%H:%M:%S")

class Client:
    def __init__(self, email, pw):
        r = requests.post(f"{BASE}/auth/login", json={"email": email, "password": pw})
        assert r.status_code == 200, f"login failed for {email}: {r.text}"
        self.tok = r.json()["accessToken"]; self.user = r.json()["user"]
    def h(self): return {"Authorization": f"Bearer {self.tok}"}
    def get(self, p, **kw): return requests.get(BASE + p, headers=self.h(), **kw)
    def post(self, p, **kw): return requests.post(BASE + p, headers=self.h(), **kw)

print("1. Auth & roles")
admin, staff, driver, cust, fleet = (Client(*c) for c in [("admin@driveeasy.pk", "admin123"), ("staff@driveeasy.pk", "staff123"),
    ("driver@driveeasy.pk", "driver123"), ("nouman@driveeasy.pk", "cust123"), ("fleet@driveeasy.pk", "fleet123")])
check("five roles can log in", {c.user["role"] for c in (admin, staff, driver, cust, fleet)} == {"ADMIN", "STAFF", "DRIVER", "CUSTOMER", "FLEET_MANAGER"})
check("no token -> 401", requests.get(f"{BASE}/bookings/my").status_code == 401)
check("wrong role -> 403", cust.get("/admin/users").status_code == 403)
check("bad input -> 400", requests.post(f"{BASE}/auth/login", json={"email": "nope"}).status_code == 400)
young = Client("young@driveeasy.pk", "cust123")

print("2. Search with live availability")
off = random.randint(40, 300)
start = datetime.now().replace(minute=0, second=0, microsecond=0) + timedelta(days=off, hours=1)
end = start + timedelta(days=2)
r = requests.get(f"{BASE}/vehicles", params={"city": "Islamabad", "category": "Sedan", "transmission": "AUTOMATIC", "startDate": iso(start), "endDate": iso(end)})
check("search returns the Islamabad sedan", r.status_code == 200 and any(v["plateNumber"] == "ICT-101" for v in r.json()), r.text[:200])
car = next(v for v in r.json() if v["plateNumber"] == "ICT-101")

print("3. Booking")
body = {"vehicleId": car["id"], "startDate": iso(start), "endDate": iso(end), "withDriver": False}
r = cust.post("/bookings", json=body)
check("self-drive booking created (verified customer)", r.status_code == 201, r.text)
bk = r.json(); rent = float(car["dailyRate"]) * 2
check("deposit is 50% of rent", abs(float(bk["depositAmount"]) - rent / 2) < 0.01)
check("double booking blocked (409)", cust.post("/bookings", json=body).status_code == 409)
r2 = requests.get(f"{BASE}/vehicles", params={"city": "Islamabad", "startDate": iso(start), "endDate": iso(end)})
check("booked vehicle disappears from live search", all(v["plateNumber"] != "ICT-101" for v in r2.json()))
check("under-21 cannot rent self-drive", young.post("/bookings", json={**body, "vehicleId": 2}).status_code == 400)

print("4. Pickup (agreement + inspection)")
files = [("photos", ("front.png", b"\x89PNG\r\n\x1a\n0000", "image/png"))]
form = {"bookingId": bk["id"], "fuelPercent": 80, "odometerKm": car["odometerKm"], "notes": "Minor scratch on rear bumper (existing)"}
check("pickup blocked before agreement accepted", staff.post("/inspections/pickup", data=form, files=files).status_code == 400)
check("customer accepts agreement", cust.post(f"/bookings/{bk['id']}/accept-agreement").json()["agreementAccepted"] is True)
r = staff.post("/inspections/pickup", data=form, files=files)
check("pickup recorded with photo", r.status_code == 201 and len(r.json()["photos"]) == 1, r.text)
vs = requests.get(f"{BASE}/vehicles/{car['id']}").json()
check("vehicle status auto-changed to RENTED", vs["status"] == "RENTED", vs["status"])

print("5. Return + billing")
ret = {"bookingId": bk["id"], "fuelPercent": 50, "odometerKm": car["odometerKm"] + 2 * 200 + 100, "newDamage": "true",
       "returnedAt": iso(end + timedelta(hours=3, minutes=30))}
r = staff.post("/inspections/return", data=ret, files=files)
check("return recorded", r.status_code == 200, r.text)
inv = r.json(); lines = {l["label"]: float(l["amount"]) for l in inv["lines"]}
check("rent = rate x 2 days", abs(lines["Rent"] - rent) < 0.01)
check("late fine = 4h x 200", lines["Late fine"] == 800.0)
check("fuel shortfall = 3 x 280", lines["Fuel shortfall"] == 840.0)
check("extra mileage = 100 km x 25", lines["Extra mileage"] == 2500.0)
check("damage flat 5000", lines["Damage"] == 5000.0)
total = rent + 800 + 840 + 2500 + 5000
check("total correct", abs(float(inv["total"]) - total) < 0.01, str(inv["total"]))
check("deposit deducted -> balance due", not inv["refund"] and abs(float(inv["balanceDue"]) - (total - rent / 2)) < 0.01)
check("invoice PDF downloads", cust.get(f"/bookings/{bk['id']}/invoice", params={"format": "pdf"}).content[:4] == b"%PDF")
check("vehicle back to AVAILABLE", requests.get(f"{BASE}/vehicles/{car['id']}").json()["status"] == "AVAILABLE")

print("5b. Early return -> refund due")
mb = requests.get(f"{BASE}/vehicles/6").json()
s6 = start.replace(hour=9) + timedelta(days=random.randint(700, 900)); e6 = s6 + timedelta(days=4)
b6 = cust.post("/bookings", json={"vehicleId": 6, "startDate": iso(s6), "endDate": iso(e6), "withDriver": False})
check("4-day booking of the Mercedes created", b6.status_code == 201, b6.text)
b6 = b6.json()
cust.post(f"/bookings/{b6['id']}/accept-agreement")
f6 = {"bookingId": b6["id"], "fuelPercent": 80, "odometerKm": mb["odometerKm"]}
check("pickup recorded", staff.post("/inspections/pickup", data=f6, files=files).status_code == 201)
r = staff.post("/inspections/return", data={**f6, "odometerKm": mb["odometerKm"] + 10}, files=files)
check("early return recorded", r.status_code == 200, r.text)
inv6 = r.json()
check("bill is 1 day of rent only", float(inv6["total"]) == float(mb["dailyRate"]), str(inv6["total"]))
check("invoice shows Refund due (deposit - bill)", inv6["refund"] and abs(float(inv6["refundDue"]) - (float(mb["dailyRate"]) * 4 / 2 - float(mb["dailyRate"]))) < 0.01, str(inv6))

print("6. Driver management")
off2 = random.randint(320, 600)
s2 = start.replace(hour=9) + timedelta(days=off2 - off); e2 = s2 + timedelta(days=1)
b2 = cust.post("/bookings", json={"vehicleId": 3, "startDate": iso(s2), "endDate": iso(e2), "withDriver": True})
check("booking with driver created", b2.status_code == 201, b2.text)
b2 = b2.json()
drv = staff.get("/drivers/available", params={"startDate": iso(s2), "endDate": iso(e2)}).json()
check("available drivers listed", len(drv) >= 1)
check("driver assigned", staff.post("/drivers/assign", json={"bookingId": b2["id"], "driverId": drv[0]["id"]}).json()["driverId"] == drv[0]["id"])
check("driver sees trip", any(t["id"] == b2["id"] for t in driver.get("/drivers/trips").json()))
check("driver toggles availability", driver.post("/drivers/availability", json={"available": False}).json()["available"] is False)
driver.post("/drivers/availability", json={"available": True})
check("customer cancels booking", cust.post(f"/bookings/{b2['id']}/cancel").json()["status"] == "CANCELLED")

print("7. Maintenance blocks booking")
m = fleet.post("/maintenance", json={"vehicleId": 5, "description": "Smoke-test service", "dueDate": str((datetime.now() + timedelta(days=1)).date())})
check("service scheduled", m.status_code == 201, m.text)
check("service started", fleet.post(f"/maintenance/{m.json()['id']}/start").json()["status"] == "IN_PROGRESS")
check("vehicle status auto = MAINTENANCE", requests.get(f"{BASE}/vehicles/5").json()["status"] == "MAINTENANCE")
s3 = start + timedelta(days=400)
check("vehicle under maintenance cannot be booked", cust.post("/bookings", json={"vehicleId": 5, "startDate": iso(s3), "endDate": iso(s3 + timedelta(days=1)), "withDriver": True}).status_code == 400)
check("service completed", fleet.post(f"/maintenance/{m.json()['id']}/complete", json={"cost": 5000, "notes": "ok"}).json()["status"] == "COMPLETED")

print("8. Notifications, feedback, complaints")
check("booking notifications present", any("confirmed" in n["message"] for n in cust.get("/notifications").json()))
check("rating accepted", cust.post("/feedback", json={"bookingId": bk["id"], "rating": 5, "comment": "great"}).status_code == 201)
check("duplicate rating blocked", cust.post("/feedback", json={"bookingId": bk["id"], "rating": 4}).status_code == 409)
c = cust.post("/complaints", json={"bookingId": bk["id"], "subject": "Smoke", "description": "test"}).json()
check("complaint starts OPEN", c["status"] == "OPEN")
check("staff resolves complaint", staff.post(f"/complaints/{c['id']}/resolve", json={"resolution": "done"}).json()["status"] == "RESOLVED")

print("9. Dashboards & reports")
d = admin.get("/dashboard").json()
check("admin dashboard has revenue per branch", len(d["revenuePerBranch"]) >= 1 and "fleetUsagePercent" in d and "mostRentedVehicles" in d)
check("fleet dashboard works", "pendingMaintenance" in fleet.get("/dashboard").json())
check("staff / driver / customer dashboards", all(x.get("/dashboard").status_code == 200 for x in (staff, driver, cust)))
check("CSV report", "Branch" in admin.get("/reports/revenue-per-branch", params={"format": "csv"}).text)
check("PDF report", admin.get("/reports/revenue-per-branch", params={"format": "pdf"}).content[:4] == b"%PDF")

print("10. Logout invalidates the JWT on the server")
tok = cust.tok
check("token valid before logout", cust.get("/auth/me").status_code == 200)
cust.post("/auth/logout")
check("same token rejected after logout (401)", requests.get(f"{BASE}/auth/me", headers={"Authorization": f"Bearer {tok}"}).status_code == 401)

print(f"\nALL SMOKE TESTS PASSED ({passed} checks)")
