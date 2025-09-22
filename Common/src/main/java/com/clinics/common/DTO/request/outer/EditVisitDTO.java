package com.clinics.common.DTO.request.outer;

import com.clinics.common.patient.VisitStatus;
import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.Size;

@Data
@ToString
public class EditVisitDTO {

    @Size(max = 1000, message = "Description length out of range")
    private String description;

    private VisitStatus status;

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
