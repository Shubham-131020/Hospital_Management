package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class AppointmentResponseDTO {

	private UUID appointmentUUID;

	private LocalDateTime localDateTime;
	private int duration;

	private UUID patientUUID;
	private String patientFirstName;
	private String patientSecondName;

    public UUID getAppointmentUUID() {
        return appointmentUUID;
    }

    public void setAppointmentUUID(UUID appointmentUUID) {
        this.appointmentUUID = appointmentUUID;
    }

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
}
