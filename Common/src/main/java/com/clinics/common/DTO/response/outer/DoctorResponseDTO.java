package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.util.Collection;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class DoctorResponseDTO {
	private UUID doctorUUID;
	private String firstName;
	private String lastName;
	private String photoUrl;
	private String licence;

	private Collection<UUID> calendarsUUID;
	private Collection<SpecializationResponseDTO> specializations;

	private Collection<UUID> patientsUUIDs; //todo get ALL cannot show patients ? however there will be only uuid so ... ?
	private Collection<UUID> medicalUnitsUUID;

    public UUID getDoctorUUID() {
        return doctorUUID;
    }

    public void setDoctorUUID(UUID doctorUUID) {
        this.doctorUUID = doctorUUID;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getLicence() {
        return licence;
    }

    public void setLicence(String licence) {
        this.licence = licence;
    }

    public Collection<UUID> getCalendarsUUID() {
        return calendarsUUID;
    }

    public void setCalendarsUUID(Collection<UUID> calendarsUUID) {
        this.calendarsUUID = calendarsUUID;
    }

    public Collection<SpecializationResponseDTO> getSpecializations() {
        return specializations;
    }

    public void setSpecializations(Collection<SpecializationResponseDTO> specializations) {
        this.specializations = specializations;
    }

    public Collection<UUID> getPatientsUUIDs() {
        return patientsUUIDs;
    }

    public void setPatientsUUIDs(Collection<UUID> patientsUUIDs) {
        this.patientsUUIDs = patientsUUIDs;
    }

    public Collection<UUID> getMedicalUnitsUUID() {
        return medicalUnitsUUID;
    }

    public void setMedicalUnitsUUID(Collection<UUID> medicalUnitsUUID) {
        this.medicalUnitsUUID = medicalUnitsUUID;
    }
}
