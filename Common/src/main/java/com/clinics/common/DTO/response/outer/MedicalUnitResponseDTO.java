package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.util.Collection;
import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class MedicalUnitResponseDTO {
	private UUID medicalUnitUUID;
	private String name;
	private String address;

    public UUID getMedicalUnitUUID() {
        return medicalUnitUUID;
    }

    public void setMedicalUnitUUID(UUID medicalUnitUUID) {
        this.medicalUnitUUID = medicalUnitUUID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    //	private Collection<UUID> doctorsUUID;
}
