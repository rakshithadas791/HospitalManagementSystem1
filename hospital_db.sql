CREATE DATABASE hospital_db;
USE hospital_db;

CREATE TABLE Patients (
  patient_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50),
  age INT,
  gender VARCHAR(10),
  contact VARCHAR(20),
  address VARCHAR(100)
);

CREATE TABLE Doctors (
  doctor_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50),
  specialization VARCHAR(50),
  contact VARCHAR(20),
  shift_time VARCHAR(20)
);

CREATE TABLE Appointments (
  appt_id INT AUTO_INCREMENT PRIMARY KEY,
  patient_id INT,
  doctor_id INT,
  date DATE,
  time TIME,
  status VARCHAR(20),
  FOREIGN KEY (patient_id) REFERENCES Patients(patient_id),
  FOREIGN KEY (doctor_id) REFERENCES Doctors(doctor_id)
);

CREATE TABLE Treatments (
  treat_id INT AUTO_INCREMENT PRIMARY KEY,
  patient_id INT,
  diagnosis VARCHAR(100),
  prescription VARCHAR(200),
  date DATE,
  FOREIGN KEY (patient_id) REFERENCES Patients(patient_id)
);

CREATE TABLE Billing (
  bill_id INT AUTO_INCREMENT PRIMARY KEY,
  patient_id INT,
  amount DECIMAL(10,2),
  bill_date DATE,
  payment_status VARCHAR(20),
  FOREIGN KEY (patient_id) REFERENCES Patients(patient_id)
);

-- Trigger
DELIMITER //
CREATE TRIGGER update_billing_after_treatment
AFTER INSERT ON Treatments
FOR EACH ROW
BEGIN
  INSERT INTO Billing (patient_id, amount, bill_date, payment_status)
  VALUES (NEW.patient_id, 500.00, CURDATE(), 'Pending');
END //
DELIMITER ;

-- Stored Procedure
DELIMITER //
CREATE PROCEDURE get_doctor_schedule(IN doc_id INT)
BEGIN
  SELECT a.appt_id, p.name AS patient_name, a.date, a.time, a.status
  FROM Appointments a
  JOIN Patients p ON a.patient_id = p.patient_id
  WHERE a.doctor_id = doc_id
  ORDER BY a.date, a.time;
END //
DELIMITER ;
