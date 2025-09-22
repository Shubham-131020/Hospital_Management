package com.clinics.common.DTO.request.outer.doctor;

import lombok.*;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;

import javax.validation.constraints.NotNull;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@ToString
public class AppointmentDTO {

//    @NotNull(message = "uuid cannot be null")
//    private UUID appointmentUUID;

	private LocalDateTime localDateTime;

//	@DurationMax(minutes = 60)
//	@DurationMin(minutes = 10)
	private int duration;

	private UUID patientUUID;
	private String patientFirstName;
	private String patientSecondName;
    private UUID doctorUUID;
    private String disease;

    private String doctorFirstName;
    private String doctorSecondName;


    public LocalDateTime getLocalDateTime() {
        return localDateTime;
    }

    public void setLocalDateTime(LocalDateTime localDateTime) {
        this.localDateTime = localDateTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public UUID getPatientUUID() {
        return patientUUID;
    }

    public void setPatientUUID(UUID patientUUID) {
        this.patientUUID = patientUUID;
    }

    public String getPatientFirstName() {
        return patientFirstName;
    }

    public void setPatientFirstName(String patientFirstName) {
        this.patientFirstName = patientFirstName;
    }

    public String getPatientSecondName() {
        return patientSecondName;
    }

    public void setPatientSecondName(String patientSecondName) {
        this.patientSecondName = patientSecondName;
    }

    public UUID getDoctorUUID() {
        return doctorUUID;
    }

    public void setDoctorUUID(UUID doctorUUID) {
        this.doctorUUID = doctorUUID;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }
    //    public UUID getAppointmentUUID() {
//        return appointmentUUID;
//    }
//
//    public void setAppointmentUUID(UUID appointmentUUID) {
//        this.appointmentUUID = appointmentUUID;
//    }
}
