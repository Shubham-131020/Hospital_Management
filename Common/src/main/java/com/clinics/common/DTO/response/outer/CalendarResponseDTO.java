package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.util.Collection;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class CalendarResponseDTO {

	private UUID calendarUUID;
	private String name;
	private UUID medicalUnitUUID;
	private Collection<UUID> appointmentsUUID;


    public UUID getCalendarUUID() {
        return calendarUUID;
    }

    public void setCalendarUUID(UUID calendarUUID) {
        this.calendarUUID = calendarUUID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getMedicalUnitUUID() {
        return medicalUnitUUID;
    }

    public void setMedicalUnitUUID(UUID medicalUnitUUID) {
        this.medicalUnitUUID = medicalUnitUUID;
    }

    public Collection<UUID> getAppointmentsUUID() {
        return appointmentsUUID;
    }

    public void setAppointmentsUUID(Collection<UUID> appointmentsUUID) {
        this.appointmentsUUID = appointmentsUUID;
    }
}
