package com.clinics.doctors.ui.client;

import com.clinics.common.DTO.response.outer.PatientResponseDTO;
import com.clinics.doctors.ui.service.JPAimpl.DoctorPatientClientImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
@Slf4j
@Controller
@RequestMapping(value = "/doctors/{doctorUUID}/patients")
public class DoctorPatientController {

	final private DoctorPatientClientImpl doctorPatientClientImpl;

	public DoctorPatientController(DoctorPatientClientImpl doctorPatientClientImpl) {
		this.doctorPatientClientImpl = doctorPatientClientImpl;
        log.info("Inside DoctorPatientController ");
	}

	@GetMapping
	public ResponseEntity<List<PatientResponseDTO>> getAllDoctorPatients(@PathVariable UUID doctorUUID){
        log.info("Inside DoctorPatientController getAllDoctorPatients (doctorUUID:)",doctorUUID);
		return ResponseEntity.ok().body(doctorPatientClientImpl.getAll(doctorUUID));
	}

	@GetMapping(value = "/{patientUUID}")
	public ResponseEntity<PatientResponseDTO> getDoctorPatient(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID patientUUID
	){log.info("Inside DoctorPatientController getDoctorPatient() doctorUUID: patientUUID",doctorUUID,patientUUID);
		return ResponseEntity.ok().body(doctorPatientClientImpl.get(doctorUUID, patientUUID));
	}

	@PostMapping(value = "/{patientUUID}")
	public ResponseEntity<PatientResponseDTO> addPatientIntoDoctor(
			@PathVariable UUID patientUUID,
			@PathVariable UUID doctorUUID) {
        log.info("Inside DoctorPatientController addPatientIntoDoctor() patientUUID: doctorUUID",patientUUID,doctorUUID);

		return ResponseEntity.status(HttpStatus.CREATED).body(doctorPatientClientImpl.save(patientUUID, doctorUUID));
	}

	@DeleteMapping(value = "/{patientUUID}")
	public ResponseEntity<Void> removePatientFromDoctor(
			@PathVariable UUID patientUUID,
			@PathVariable UUID doctorUUID) {
        log.info("Inside DoctorPatientController removePatientFromDoctor() patientUUID: patientUUID",patientUUID,doctorUUID);
		doctorPatientClientImpl.delete(doctorUUID, patientUUID);
        log.info("DoctorPatientController removed patientUUID:",patientUUID,doctorUUID);
		return ResponseEntity.ok().build();
	}
}