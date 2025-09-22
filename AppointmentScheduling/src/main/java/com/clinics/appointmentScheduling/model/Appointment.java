package com.clinics.appointmentScheduling.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private Long id;

    @Column(updatable = false,
            nullable = false,
            unique = true)
    private UUID appointmentUUID;
    private LocalDateTime localDateTime;

    @DurationMax(minutes = 60)
    @DurationMin(minutes = 10)
    private Duration duration;

//    @Column(updatable = true,
//            nullable = false,
//            unique = false)
    private UUID patientUUID;
    @NotBlank(message = "fistName is mandatory")
    @Size(min = 2, max = 100, message = "firstName length out of range")
    private String patientFirstName;
    @NotBlank(message = "fistName is mandatory")
    @Size(min = 2, max = 100, message = "firstName length out of range")
    private String patientSecondName;

//    @Column(updatable = false,
//            nullable = false,
//            unique = true)
    private UUID doctorUUID;
    private String disease;
    private String doctorFirstName;
    private String doctorLastName;

}
