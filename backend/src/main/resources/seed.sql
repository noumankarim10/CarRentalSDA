-- CRFMS seed data (idempotent via INSERT IGNORE). Passwords are BCrypt hashes (see README for demo logins).
INSERT IGNORE INTO branches (id,name,city,address,phone,active) VALUES
 (1,'DriveEasy Islamabad F-7','Islamabad','Jinnah Super Market, F-7 Markaz','051-1111111',1),
 (2,'DriveEasy Lahore Gulberg','Lahore','MM Alam Road, Gulberg III','042-2222222',1),
 (3,'DriveEasy Karachi Clifton','Karachi','Block 4, Clifton','021-3333333',1);

INSERT IGNORE INTO vehicle_categories (id,name,description,daily_rate) VALUES
 (1,'Economy','Small, fuel-efficient city cars',4500.00),
 (2,'Sedan','Comfortable mid-size sedans',7000.00),
 (3,'SUV','Spacious SUVs for families and long trips',12000.00),
 (4,'Luxury','Premium executive cars',20000.00);

-- Users: 1 admin, 2 staff (Islamabad), 3 driver, 4 customer (Nouman), 5 fleet manager,
--        6 under-21 customer, 7 expired-license customer (both for demoing the self-drive block)
INSERT IGNORE INTO users (id,role,full_name,email,password_hash,phone,date_of_birth,active,created_at,license_number,license_expiry,blacklisted,branch_id,available,driver_license_no) VALUES
 (1,'ADMIN','Ayesha Admin','admin@driveeasy.pk','$2b$10$qb3Op07mslulQdKYmJOWUe3urWGuIjQlh9C3pa/D.vMG2hjEpOTli','0300-0000001','1985-03-14',1,NOW(),NULL,NULL,NULL,NULL,NULL,NULL),
 (2,'STAFF','Salman Staff','staff@driveeasy.pk','$2b$10$ngJXpIcS3b01YmTkYvmWEuW7NvNhqzPGJ/D0ZgbGFv4kSyv0O0dUO','0300-0000002','1992-07-21',1,NOW(),NULL,NULL,NULL,1,NULL,NULL),
 (3,'DRIVER','Dawood Driver','driver@driveeasy.pk','$2b$10$jusOzxZM0i5adcppkfHO/eEw5/3w0rThvJaFm0zzehxz6.L5jBnWW','0300-0000003','1988-11-02',1,NOW(),NULL,NULL,NULL,NULL,1,'DL-ISB-7781'),
 (4,'CUSTOMER','Nouman Karim','nouman@driveeasy.pk','$2b$10$sxLAMm7DUKQgUmWwnF1KrurQdez3c4yjXA.Ee4v8EH7X.ye5Zzp8S','0300-0000004','2000-05-12',1,NOW(),'LIC-4455-2020','2031-05-12',0,NULL,NULL,NULL),
 (5,'FLEET_MANAGER','Farhan Fleet','fleet@driveeasy.pk','$2b$10$Z/B2/pQVzo/NS5.lLCJQ7uJUHgHp.M6jHsjZDuHibd3jhazai.SF.','0300-0000005','1987-01-30',1,NOW(),NULL,NULL,NULL,NULL,NULL,NULL),
 (6,'CUSTOMER','Yasir Young','young@driveeasy.pk','$2b$10$sxLAMm7DUKQgUmWwnF1KrurQdez3c4yjXA.Ee4v8EH7X.ye5Zzp8S','0300-0000006','2008-02-02',1,NOW(),'LIC-9001-2025','2031-02-02',0,NULL,NULL,NULL),
 (7,'CUSTOMER','Erum Expired','expired@driveeasy.pk','$2b$10$sxLAMm7DUKQgUmWwnF1KrurQdez3c4yjXA.Ee4v8EH7X.ye5Zzp8S','0300-0000007','1995-09-09',1,NOW(),'LIC-1234-2015','2024-01-01',0,NULL,NULL,NULL);

INSERT IGNORE INTO documents (id,customer_id,type,status,file_path,original_name,review_note,reviewed_by,uploaded_at) VALUES
 (1,4,'CNIC','APPROVED',NULL,'cnic-seed.png','Seeded','Salman Staff',NOW()),
 (2,4,'LICENSE','APPROVED',NULL,'license-seed.png','Seeded','Salman Staff',NOW()),
 (3,6,'CNIC','PENDING',NULL,'cnic-young.png',NULL,NULL,NOW()),
 (4,7,'LICENSE','PENDING',NULL,'license-expired.png',NULL,NULL,NOW());

INSERT IGNORE INTO vehicles (id,vehicle_type,make,model,plate_number,model_year,color,transmission,category_id,branch_id,daily_rate,status,odometer_km,service_interval_km,photo_url,retired) VALUES
 (1,'CAR','Toyota','Corolla Altis','ICT-101',2022,'White','AUTOMATIC',2,1,NULL,'AVAILABLE',18500,10000,NULL,0),
 (2,'CAR','Suzuki','Alto VXL','ICT-202',2021,'Silver','MANUAL',1,1,NULL,'AVAILABLE',32100,5000,NULL,0),
 (3,'CAR','Honda','Civic Oriel','LHR-303',2023,'Black','AUTOMATIC',2,2,7500.00,'AVAILABLE',9400,10000,NULL,0),
 (4,'CAR','Toyota','Fortuner Sigma 4','LHR-404',2022,'Grey','AUTOMATIC',3,2,NULL,'AVAILABLE',41900,10000,NULL,0),
 (5,'CAR','Suzuki','Cultus VXL','KHI-505',2020,'Red','MANUAL',1,3,NULL,'AVAILABLE',55200,5000,NULL,0),
 (6,'CAR','Mercedes-Benz','C200','KHI-606',2023,'Blue','AUTOMATIC',4,3,NULL,'AVAILABLE',7800,10000,NULL,0);

-- Two completed rentals (with billing lines) and one upcoming booking for the demo customer
INSERT IGNORE INTO bookings (id,customer_id,vehicle_id,pickup_branch_id,return_branch_id,start_date,end_date,with_driver,driver_id,status,daily_rate,rent_amount,deposit_amount,deposit_paid,payment_reference,agreement_accepted,agreement_accepted_at,agreement_accepted_by,picked_up_at,returned_at,total_billed,balance_due,created_at) VALUES
 (1,4,1,1,1,DATE_SUB(NOW(),INTERVAL 20 DAY),DATE_SUB(NOW(),INTERVAL 17 DAY),0,NULL,'COMPLETED',7000.00,21000.00,10500.00,1,'SIM-SEED0001',1,DATE_SUB(NOW(),INTERVAL 21 DAY),4,DATE_SUB(NOW(),INTERVAL 20 DAY),DATE_SUB(NOW(),INTERVAL 17 DAY),21000.00,10500.00,DATE_SUB(NOW(),INTERVAL 22 DAY)),
 (2,4,3,2,2,DATE_SUB(NOW(),INTERVAL 10 DAY),DATE_SUB(NOW(),INTERVAL 8 DAY),1,3,'COMPLETED',7500.00,15000.00,7500.00,1,'SIM-SEED0002',1,DATE_SUB(NOW(),INTERVAL 11 DAY),4,DATE_SUB(NOW(),INTERVAL 10 DAY),DATE_SUB(NOW(),INTERVAL 8 DAY),18000.00,10500.00,DATE_SUB(NOW(),INTERVAL 12 DAY)),
 (3,4,2,1,1,DATE_ADD(NOW(),INTERVAL 2 DAY),DATE_ADD(NOW(),INTERVAL 4 DAY),0,NULL,'CONFIRMED',4500.00,9000.00,4500.00,1,'SIM-SEED0003',0,NULL,NULL,NULL,NULL,NULL,NULL,NOW());

INSERT IGNORE INTO charges (id,charge_type,booking_id,description,quantity,unit_price,amount) VALUES
 (1,'RENT',1,'Vehicle rent',3.00,7000.00,21000.00),
 (2,'RENT',2,'Vehicle rent',2.00,7500.00,15000.00),
 (3,'DRIVER',2,'Driver charges',2.00,1500.00,3000.00);

INSERT IGNORE INTO maintenance_records (id,vehicle_id,description,due_date,due_km,status,cost,notes,odometer_at_service,completed_at,created_at) VALUES
 (1,4,'Oil change & 10,000 km service',NULL,42000,'SCHEDULED',NULL,NULL,NULL,NULL,NOW()),
 (2,2,'Brake inspection',DATE_ADD(CURDATE(),INTERVAL 5 DAY),NULL,'SCHEDULED',NULL,NULL,NULL,NULL,NOW()),
 (3,1,'Initial service',DATE_SUB(CURDATE(),INTERVAL 90 DAY),NULL,'COMPLETED',6500.00,'Filters replaced',8500,DATE_SUB(NOW(),INTERVAL 90 DAY),DATE_SUB(NOW(),INTERVAL 100 DAY));

INSERT IGNORE INTO feedback (id,booking_id,customer_id,rating,comment_text,created_at) VALUES
 (1,1,4,5,'Smooth pickup and a very clean car.',DATE_SUB(NOW(),INTERVAL 16 DAY));
INSERT IGNORE INTO complaints (id,customer_id,booking_id,subject,description,status,created_at) VALUES
 (1,4,2,'Driver arrived late','The driver arrived 25 minutes after the scheduled pickup time.','OPEN',DATE_SUB(NOW(),INTERVAL 7 DAY));
INSERT IGNORE INTO notifications (id,user_id,type,message,is_read,ref_key,created_at) VALUES
 (1,4,'BOOKING','Booking #3 confirmed: Suzuki Alto VXL. Deposit of Rs 4,500 received.',0,'SEED:BOOKING:3',NOW());
