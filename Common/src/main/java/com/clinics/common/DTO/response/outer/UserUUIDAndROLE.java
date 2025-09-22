package com.clinics.common.DTO.response.outer;

import lombok.*;

import java.util.UUID;

@Data
/*@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PUBLIC)*/
@AllArgsConstructor
@NoArgsConstructor
//@Builder(toBuilder = true)
@Builder
public class UserUUIDAndROLE {
	private UUID userUUID;
	private String role;

    public UUID getUserUUID() {
        return userUUID;
    }

    public void setUserUUID(UUID userUUID) {
        this.userUUID = userUUID;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
