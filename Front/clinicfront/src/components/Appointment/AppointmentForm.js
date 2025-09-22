import React, { useState, useEffect } from "react";
import axios from "axios";
import { URLs } from "../../URLs";

export const AppointmentForm = () => {
  const [selectedDoctor, setSelectedDoctor] = useState("");
  const [selectedPatient, setSelectedPatient] = useState("");
  const [appointmentDate, setAppointmentDate] = useState("");
  const [appointmentTime, setAppointmentTime] = useState("");
  const [disease, setDisease] = useState("");
  const [duration, setDuration] = useState("");
  const [doctors, setDoctors] = useState([]);
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);

  const durations = [10, 15, 20, 25, 30]; // in minutes

  useEffect(() => {
    const fetchDoctors = async () => {
      try {
        const token = localStorage.getItem("token");
        const response = await axios.get(URLs.GET_ALL_DOCTORS, {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        });
        setDoctors(response.data);
      } catch (error) {
        console.error("Failed to fetch doctors:", error);
      }
    };

    const fetchPatients = async () => {
      try {
        const token = localStorage.getItem("token");
        const response = await axios.get(URLs.GET_ALL_PATIENTS, {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        });
        setPatients(response.data);
      } catch (error) {
        console.error("Failed to fetch patients:", error);
      }
    };

    const loadAll = async () => {
      setLoading(true);
      await Promise.all([fetchDoctors(), fetchPatients()]);
      setLoading(false);
    };

    loadAll();
  }, []);

  const handleBookAppointment = async () => {
    if (
      !selectedPatient ||
      !selectedDoctor ||
      !appointmentDate ||
      !appointmentTime ||
      !disease ||
      !duration
    ) {
      alert("Please fill in all the fields");
      return;
    }

    // Find patient info for first and last name
    const patient = patients.find((p) => p.patientUUID === selectedPatient);
    if (!patient) {
      alert("Invalid patient selected");
      return;
    }

    // Find doctor info for first and last name
    const doctor = doctors.find((d) => d.doctorUUID === selectedDoctor);
    if (!doctor) {
      alert("Invalid doctor selected");
      return;
    }

    const token = localStorage.getItem("token");

    const appointmentData = {
      disease,
      doctorFirstName: doctor.firstName,
      doctorSecondName: doctor.lastName,
      doctorUUID: doctor.doctorUUID,
      duration: parseInt(duration),
      localDateTime: `${appointmentDate}T${appointmentTime}:00`, // combine date + time
      patientFirstName: patient.firstName,
      patientSecondName: patient.lastName,
      patientUUID: patient.patientUUID,
    };

    try {
      const response = await axios.post(
        URLs.REGISTER_APPOINTMENT,
        appointmentData,
        {
          headers: {
            Authorization: `Bearer ${token}`,
            "Content-Type": "application/json",
          },
        }
      );

      if (response.status === 201 || response.status === 200) {
        alert("✅ Appointment successfully booked!");
        setSelectedDoctor("");
        setSelectedPatient("");
        setAppointmentDate("");
        setAppointmentTime("");
        setDisease("");
        setDuration("");
      } else {
        alert("❌ Failed to book appointment. Please try again.");
      }
    } catch (error) {
      console.error("Error booking appointment:", error);
      alert("❌ Error booking appointment. Check console for more details.");
    }
  };

  return (
    <div
      style={{
        maxWidth: "400px",
        margin: "30px auto",
        padding: "20px",
        border: "1px solid #ccc",
        borderRadius: "10px",
      }}
    >
      <h2>Book an Appointment</h2>

      {/* Patient dropdown */}
      <label>Select Patient:</label>
      <select
        value={selectedPatient}
        onChange={(e) => setSelectedPatient(e.target.value)}
        style={{ width: "100%", marginBottom: "10px", padding: "8px" }}
      >
        <option value="">-- Choose Patient --</option>
        {!loading &&
          patients.map((patient) => (
            <option key={patient.patientUUID} value={patient.patientUUID}>
              {patient.firstName} {patient.lastName}
            </option>
          ))}
      </select>

      {/* Doctor dropdown */}
      <label>Select Doctor:</label>
      <select
        value={selectedDoctor}
        onChange={(e) => setSelectedDoctor(e.target.value)}
        style={{ width: "100%", marginBottom: "10px", padding: "8px" }}
      >
        <option value="">-- Choose Doctor --</option>
        {!loading &&
          doctors.map((doc) => (
            <option key={doc.doctorUUID} value={doc.doctorUUID}>
              {doc.firstName} {doc.lastName}
            </option>
          ))}
      </select>

      {/* Date input */}
      <label>Appointment Date:</label>
      <input
        type="date"
        value={appointmentDate}
        onChange={(e) => setAppointmentDate(e.target.value)}
        style={{ width: "100%", marginBottom: "10px", padding: "8px" }}
      />

      {/* Time input */}
      <label>Appointment Time:</label>
      <input
        type="time"
        value={appointmentTime}
        onChange={(e) => setAppointmentTime(e.target.value)}
        style={{ width: "100%", marginBottom: "10px", padding: "8px" }}
      />

      {/* Disease input */}
      <label>Disease Description:</label>
      <input
        type="text"
        placeholder="Enter disease"
        value={disease}
        onChange={(e) => setDisease(e.target.value)}
        style={{ width: "100%", marginBottom: "10px", padding: "8px" }}
      />

      {/* Duration dropdown */}
      <label>Appointment Duration (minutes):</label>
      <select
        value={duration}
        onChange={(e) => setDuration(e.target.value)}
        style={{ width: "100%", marginBottom: "15px", padding: "8px" }}
      >
        <option value="">-- Select Duration --</option>
        {durations.map((d) => (
          <option key={d} value={d}>
            {d}
          </option>
        ))}
      </select>

      {/* Submit button */}
      <button
        onClick={handleBookAppointment}
        style={{
          width: "100%",
          padding: "10px",
          backgroundColor: "#4d1919",
          color: "white",
          border: "none",
          borderRadius: "5px",
          cursor: "pointer",
        }}
      >
        Book Appointment
      </button>
    </div>
  );
};

export default AppointmentForm;
