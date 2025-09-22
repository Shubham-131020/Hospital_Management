package com.clinics.patient.service;

import com.clinics.common.DTO.request.outer.EditVisitDTO;
import com.clinics.common.DTO.request.outer.VisitDTO;
import com.clinics.common.exception.validators.AppointmentAlreadyBookedException;
import com.clinics.common.patient.VisitStatus;
import com.clinics.patient.client.PatientClient;
import com.clinics.patient.entity.Patient;
import com.clinics.patient.entity.Visit;
import com.clinics.patient.exception.PatientNotFoundException;
import com.clinics.patient.exception.RemovalOfFinishedVisitException;
import com.clinics.patient.exception.VisitNotFoundException;
import com.clinics.patient.repository.PatientRepository;
import com.clinics.patient.repository.VisitRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import javax.transaction.Transactional;
import java.util.Optional;
import java.util.UUID;
@Slf4j
@Service
public class VisitServiceImpl implements VisitService {
    private PatientClient patientClient;
    private VisitRepository visitRepository;
    private PatientRepository patientRepository;
    private ModelMapper modelMapper;
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public VisitServiceImpl(PatientClient patientClient, VisitRepository visitRepository, PatientRepository patientRepository, ModelMapper modelMapper) {
        this.patientClient = patientClient;
        this.visitRepository = visitRepository;
        this.patientRepository = patientRepository;
        this.modelMapper = modelMapper;
        log.info("VisitServiceImpl ");
    }

    //TODO delete visit in doctor by edditing appointment
    //TODO sprawdz tylko czy jest mozliwosc usuniecia pacjeta z appointmentu jak sie rozmysli bez usuwania calego appointment
    //TODo use ifPresentOrElse

    @Override
    @Transactional
    public void deleteByUuid(UUID visitUUID) {
        log.info("delete by Visit with ",visitUUID);
        Optional<Visit> visit = visitRepository.findByVisitUUID(visitUUID);
        log.info("got the Visit with ",visit);

        if(visit.isEmpty()){
            log.info("Visit is empty with  ",visit);
            throw new VisitNotFoundException(visitUUID);
        }

        if(visit.get().getStatus().equals(VisitStatus.FINISHED)){
            log.info("Visit is finished with  ",visit);
            throw new RemovalOfFinishedVisitException(visitUUID);
        }else {
            visitRepository.deleteByVisitUUID(visitUUID);
            log.info("Visit deleted successfully with ",visit);
        }
    }

    @Override
    public void editVisit(UUID visitUUID, EditVisitDTO editVisitDTO) {
        log.info("edit Visit with ",visitUUID);
        Optional<Visit> visit = visitRepository.findByVisitUUID(visitUUID);
        log.info("got the Visit with ",visit);

        visit.ifPresentOrElse(
                theVisit -> {
                    theVisit.setStatus(editVisitDTO.getStatus());
                    log.info("Visit status changed successfully with ",theVisit);
                    theVisit.setDescription(editVisitDTO.getDescription());
                    log.info("Visit description changed successfully with ",theVisit);
                    visitRepository.save(theVisit);
                    log.info("Visit saved successfully with ",theVisit);
                },
                () -> {
                    log.info("Visit not found with ",visit);
                    throw new VisitNotFoundException(visitUUID);}
            );
    }

    @Override
    @Transactional
    public Visit registerVisit(UUID patientUUID, VisitDTO visitDTO) {
        log.info("register Visit with ",visitDTO);
        Optional<Patient> patient = patientRepository.findByPatientUUID(patientUUID);
        log.info("got the Patient with ",patient);
        Visit visit = modelMapper.map(visitDTO, Visit.class);

        patient.ifPresentOrElse(
                thePatient -> {
                    log.info("Visit created successfully with ",thePatient);
                    visit.setPatient(thePatient);
                    log.info("Visit created successfully with ",visit);
                    thePatient.getVisits().add(visit);
                    log.info("Visit created successfully with ",thePatient);
                    patientRepository.save(thePatient);
                    log.info("Visit saved successfully with ",thePatient);
                    registerVisitInDoctorService(visitDTO, visit, thePatient);
                    log.info("Visit saved successfully");
                },
                () -> {
                    log.info("Visit not found with ",visit);
                    throw new PatientNotFoundException(patientUUID);
                }
        );
        log.info("Visit created successfully with ",visit);
        return visit;
    }
    @Override
    public Visit findByUuid(UUID visitUUID) {
        log.info("find by Visit with ",visitUUID);
        Optional<Visit> visit = visitRepository.findByVisitUUID(visitUUID);
        log.info("got the Visit with ",visit);

        if(visit.isPresent()) {
            log.info("Visit found successfully with ",visit);
            return visit.get();
        }else{
            log.info("Visit not found with ",visit);
            throw new VisitNotFoundException(visitUUID);
        }
    }

    private void registerVisitInDoctorService(VisitDTO visitDTO, Visit visit, Patient thePatient) {
        log.info("registerVisitInDoctorService with ",visitDTO);
        try{
            log.info("registerVisitInDoctorService with ",visit);
            patientClient.registerVisit(thePatient, visitDTO);
            log.info("Visit registered successfully with ",visit);
        }catch (HttpClientErrorException e){
            log.info("Visit not found with ",visit);
            visitRepository.deleteByVisitUUID(visit.getVisitUUID());
            log.info("Visit deleted successfully with ",visit);

            if(e.getRawStatusCode() == HttpStatus.CONFLICT.value()) {

                logger.error(String.format("Appointment is already booked, appointment uuid: '%s'", visitDTO.getAppointmentUUID()), e);
                throw new AppointmentAlreadyBookedException(visitDTO.getAppointmentUUID());
            }else{
                logger.error(String.format("Error adding visit in doctor service, deleting visit for patient with uuid: '%s'", thePatient.getPatientUUID()), e);
                throw e;
            }
        }
    }
}
