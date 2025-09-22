package com.clinics.patient.service;

import com.clinics.common.DTO.request.outer.EditPatientDTO;
import com.clinics.common.DTO.request.outer.RegisterPatientDTO;
import com.clinics.common.DTO.response.outer.DoctorResponseDTO;
import com.clinics.common.DTO.response.outer.PatientRegisterResponseDTO;
import com.clinics.patient.client.PatientClient;
import com.clinics.patient.entity.Patient;
import com.clinics.patient.entity.Visit;
import com.clinics.patient.exception.PatientNotFoundException;
import com.clinics.patient.repository.PatientRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.util.*;

@Slf4j
@Service
@Transactional
public class PatientServiceImpl implements PatientService{
    final private PatientRepository patientRepository;
    final private ModelMapper modelMapper;
    final private RestTemplate restTemplate;
    final private PatientClient patientClient;

    @Autowired
    public PatientServiceImpl(PatientRepository patientRepository, ModelMapper modelMapper, RestTemplate restTemplate, PatientClient patientClient) {
        this.patientRepository = patientRepository;
        this.modelMapper = modelMapper;
        this.restTemplate = restTemplate;
        this.patientClient = patientClient;
        log.info("PatientServiceImpl ");
    }

    @Override
    public PatientRegisterResponseDTO addPatient(RegisterPatientDTO registerPatientDTO, HttpServletRequest request) {
        log.info("Inside addPatient method registerPatientDTO",registerPatientDTO);
        try{
            patientClient.activatePatientInAuth(registerPatientDTO, request);
        } catch (Exception e) {
            log.error("Exception in addPatient method",e);
            throw new NoSuchElementException("There is no such user in AUTH or something else went wrong");
        }

        var patient = modelMapper.map(registerPatientDTO, Patient.class);
        patientRepository.save(patient);
        log.info("Patient added successfully",patient);

        return modelMapper.map(patient, PatientRegisterResponseDTO.class);
    }

    @Override
    public List<Patient> findAll() {
        log.info("Inside findAll method");
        return patientRepository.findAll();
    }

    @Override
    public Patient findByUuid(UUID patientUUID) {
        log.info("Inside findByUuid method",patientUUID);
        Optional<Patient> patient = patientRepository.findByPatientUUID(patientUUID);
        log.info("Patient found successfully",patient);

        if(patient.isPresent()){
            log.info("Patient found successfully",patient);
            return patient.get();
        }else{
            log.info("Patient not found",patient);
            throw new PatientNotFoundException(patientUUID);
        }
    }

    @Override
    public Optional<Patient> findById(Long ID) {
        log.info("Inside findById method",ID);
        return patientRepository.findById(ID);
    }
    @Override
    public void deleteByUuid(UUID patientUUID) {
        //TODO catch exception
        String uri = String.format("http://auth/auth/users/%s", patientUUID);
        restTemplate.delete(uri);

        patientRepository.deleteByPatientUUID(patientUUID);
        log.info("Patient deleted successfully with patientUUID",patientUUID);
    }
    @Override
    public void editPatient(UUID patientUUID, EditPatientDTO editPatientDTO) {
        log.info("Inside editPatient method",patientUUID,editPatientDTO);
        Optional<Patient> existingPatient = patientRepository.findByPatientUUID(patientUUID);
        log.info("Patient found successfully",existingPatient);

        existingPatient.ifPresentOrElse(
                patient -> {
                    modelMapper.map(editPatientDTO, patient);
                    patientRepository.save(patient);
                    log.info("Patient edited successfully",patient);
                },
                () -> {
                    log.info("Patient not found",patientUUID);
                    throw new PatientNotFoundException(patientUUID);
                }
        );
    }
    @Override
    public List<Visit> findAllVisits(UUID patientUUID) {
        log.info("Inside findAllVisits method",patientUUID);
        Optional<Patient> patient = patientRepository.findByPatientUUID(patientUUID);
        log.info("if Patient found successfully",patient);

        if(patient.isPresent()) {
            log.info("Patient found successfully",patient);
            return patient.get().getVisits();
        }else{
            log.info("Patient not found",patientUUID);
            throw new PatientNotFoundException(patientUUID);
        }
    }
}
