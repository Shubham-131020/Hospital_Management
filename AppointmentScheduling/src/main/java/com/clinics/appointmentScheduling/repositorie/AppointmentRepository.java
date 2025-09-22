package com.clinics.appointmentScheduling.repositorie;

import com.clinics.appointmentScheduling.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment,Long> {

    Optional<Appointment> findByAppointmentUUID(UUID uuid);
    boolean existsByAppointmentUUID(UUID uuid);
    void deleteByAppointmentUUID(UUID uuid);

    List<Appointment> findByDoctorUUID(UUID doctorUUID);

    List<Appointment> findByPatientUUID(UUID patientUUID);
}
