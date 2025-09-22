package com.clinics.patient.service;

import com.clinics.common.DTO.request.outer.DiseaseDTO;
import com.clinics.patient.entity.Disease;
import com.clinics.patient.entity.Visit;
import com.clinics.patient.exception.DiseaseNotFoundException;
import com.clinics.patient.exception.VisitNotFoundException;
import com.clinics.patient.repository.DiseaseRepository;
import com.clinics.patient.repository.VisitRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.transaction.Transactional;
import java.util.Optional;
import java.util.UUID;
@Slf4j
@Service
public class DiseaseServiceImpl implements DiseaseService{
    final private DiseaseRepository diseaseRepository;
    final private VisitRepository visitRepository;
    final private ModelMapper modelMapper;
    final private RestTemplate restTemplate;

    public DiseaseServiceImpl(DiseaseRepository diseaseRepository, VisitRepository visitRepository, ModelMapper modelMapper, RestTemplate restTemplate) {
        this.diseaseRepository = diseaseRepository;
        this.visitRepository = visitRepository;
        this.modelMapper = modelMapper;
        this.restTemplate = restTemplate;
        log.info("Inside DiseaseServiceImpl ");
    }

    @Override
    public Disease addDisease(UUID visitUUID, DiseaseDTO diseaseDTO) {
        log.info("Inside DiseaseServiceImpl addDisease",visitUUID,diseaseDTO);
        Optional<Visit> visit = visitRepository.findByVisitUUID(visitUUID);
        log.info("Visit found",visit);
        Disease disease = modelMapper.map(diseaseDTO, Disease.class);

        if(visit.isEmpty()){
            log.info("Visit not found",visitUUID);
            throw new VisitNotFoundException(visitUUID);
        }

        visit.ifPresent(theVisit-> {
            log.info("Visit found",theVisit);
            disease.getVisits().add(theVisit);
            diseaseRepository.save(disease);
            log.info("disease added successfully ",disease);
        });

        return disease;
    }

    @Override
    @Transactional
    public void removeDisease(UUID diseaseUUID) {
        log.info("Inside DiseaseServiceImpl removeDisease()",diseaseUUID);
        Optional<Disease> disease = diseaseRepository.findByDiseaseUUID(diseaseUUID);
        log.info("Inside DiseaseServiceImpl removeDisease() disease got ",disease);

        if(disease.isEmpty()){
            log.info("Inside DiseaseServiceImpl removeDisease() is empty");
            throw new DiseaseNotFoundException(diseaseUUID);
        }

        diseaseRepository.deleteDiseaseByDiseaseUUID(diseaseUUID);
        log.info("disease deleted successfully with ",diseaseUUID);
    }
}
