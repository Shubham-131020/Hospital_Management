package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.util.UUID;

@Data
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Builder(toBuilder = true)
public class SpecializationResponseDTO {
	private UUID specializationUUID;
	private String name;


    public UUID getSpecializationUUID() {
        return specializationUUID;
    }

    public void setSpecializationUUID(UUID specializationUUID) {
        this.specializationUUID = specializationUUID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
