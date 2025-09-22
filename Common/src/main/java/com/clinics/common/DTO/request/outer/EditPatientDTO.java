package com.clinics.common.DTO.request.outer;

import lombok.Data;
import lombok.ToString;
import org.hibernate.validator.constraints.pl.PESEL;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
@ToString
public class EditPatientDTO {

	@PESEL
	@Size(min = 11, max = 11, message = "pesel must have exactly 11 characters")
	private String pesel;

	@Size(min = 2, max = 100, message = "firstName length out of range")
	private String firstName;

	@Size(min = 3, max = 100, message = "lastName length out of range")
	private String lastName;

	@Size(min = 3, max = 100, message = "length out of range ")
	private String photoUrl;

    public String getPesel() {
        return pesel;
    }

    public void setPesel(String pesel) {
        this.pesel = pesel;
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
}
