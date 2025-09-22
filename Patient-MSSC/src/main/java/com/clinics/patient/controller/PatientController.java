package com.clinics.patient.controller;

import com.clinics.common.DTO.request.outer.EditPatientDTO;
import com.clinics.common.DTO.request.outer.RegisterPatientDTO;
import com.clinics.common.DTO.response.outer.PatientRegisterResponseDTO;
import com.clinics.patient.entity.Patient;
import com.clinics.patient.entity.Visit;
import com.clinics.patient.service.PatientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
@Slf4j
@RestController
@RequestMapping(value = "/patients")
public class PatientController {
    final private PatientService patientService;

    public PatientController(PatientService patientService) {

        this.patientService = patientService;
        log.info("PatientController");
    }

    @GetMapping
    public List<Patient> list() {
        log.info("PatientController list() getting all patients");
        return patientService.findAll();
    }

    @GetMapping(path = "/{patientUUID}")
    public Patient getPatientByUUID(@PathVariable UUID patientUUID){
        log.info("PatientController getPatientByUUID()",patientUUID);
        return patientService.findByUuid(patientUUID);
    }

    @PostMapping
    public ResponseEntity<PatientRegisterResponseDTO> registerPatient(@RequestBody RegisterPatientDTO registerPatientDTO, HttpServletRequest request){
        log.info("PatientController registerPatient() registerPatientDTO",registerPatientDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(patientService.addPatient(registerPatientDTO, request));
    }

    @PatchMapping(path = "/{patientUUID}")
    public void editPatient(@PathVariable UUID patientUUID, @RequestBody EditPatientDTO patient) {
        log.info("PatientController editPatient() patientUUID editPatientDTO",patientUUID,patient);
        patientService.editPatient(patientUUID, patient);
        log.info("patientUUID editPatientDTO edited successfully",patientUUID,patient);
    }

    @GetMapping(path = "/{patientUUID}/visits")
    public List<Visit> getAllVisits(@PathVariable UUID patientUUID) {
        log.info("PatientController getAllVisits() patientUUID",patientUUID);
        return patientService.findAllVisits(patientUUID);
    }

    @DeleteMapping(path = "/{patientUUID}")
    public void deletePatient(@PathVariable UUID patientUUID) {
        log.info("PatientController deletePatient() patientUUID",patientUUID);
        patientService.deleteByUuid(patientUUID);
        log.info("patientUUID Deleted successfully",patientUUID);
    }
}