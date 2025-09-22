package com.clinics.common.DTO.request.outer;

import com.clinics.common.patient.VisitStatus;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@ToString
public class VisitDTO {

    @NotNull(message = "Uuid cannot be null")
    private UUID doctorUUID;

    @NotNull(message = "Uuid cannot be null")
    private UUID appointmentUUID;

    @NotNull(message = "Uuid cannot be null")
    private UUID calendarUUID;

    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime date;

    @Size(max = 1000, message = "Description length out of range")
    private String description;

    private VisitStatus status = VisitStatus.NEW;


    public UUID getDoctorUUID() {
        return doctorUUID;
    }

    public void setDoctorUUID(UUID doctorUUID) {
        this.doctorUUID = doctorUUID;
    }

    public UUID getAppointmentUUID() {
        return appointmentUUID;
    }

    public void setAppointmentUUID(UUID appointmentUUID) {
        this.appointmentUUID = appointmentUUID;
    }

    public UUID getCalendarUUID() {
        return calendarUUID;
    }

    public void setCalendarUUID(UUID calendarUUID) {
        this.calendarUUID = calendarUUID;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public void setStatus(VisitStatus status) {
        this.status = status;
    }
}
