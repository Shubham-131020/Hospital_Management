package com.clinics.common.DTO.request.outer.doctor;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.UUID;

@Data
@ToString
public class RegisterDoctorDTO {

    @NotNull(message = "uuid cannot be null")
    private UUID doctorUUID;


    @NotBlank(message = "fistName is mandatory")
    @Size(min = 2, max = 100, message = "firstName length out of range")
    private String firstName;

    @NotBlank(message = "lastName is mandatory")
    @Size(min = 3, max = 100, message = "lastName length out of range")
    private String lastName;


    @Size(max = 500, message = "photoUrl length out of range ")
    private String photoUrl;

    //	todo @PESEL for test
//	@NotBlank(message = "licence is mandatory")
//	@Size(max = 100, message = "licence length out of range ")
    private String licence;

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
}


