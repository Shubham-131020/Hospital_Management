package com.clinics.appointmentScheduling.service;

import com.clinics.appointmentScheduling.model.Appointment;
import com.clinics.common.DTO.request.outer.doctor.AppointmentDTO;
import com.clinics.common.DTO.response.outer.AppointmentResponseDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

public interface AppointmentSchedulingService {
    List<AppointmentResponseDTO> getAllDTO();
    AppointmentResponseDTO getDTOByUUID(UUID appointmentUUID);
    Appointment getByUUID(UUID appointmentUUID);
    AppointmentResponseDTO save(AppointmentDTO registerAppointmentDTO, HttpServletRequest request);
    void delete(UUID uuid);
    List<Appointment> getAppointmentByDoctorId(UUID doctorUUID);
    List<Appointment> getAppointmentByPatientId(UUID patientUUID);
}
