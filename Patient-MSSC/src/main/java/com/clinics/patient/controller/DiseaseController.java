package com.clinics.patient.controller;

import com.clinics.common.DTO.request.outer.DiseaseDTO;
import com.clinics.patient.entity.Disease;
import com.clinics.patient.service.DiseaseService;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;
@Slf4j
@RestController
@JsonDeserialize(using = LocalDateDeserializer.class)
@RequestMapping(value = "patients/{patientUUID}/visits/{visitUUID}/disease")
public class DiseaseController {
    final private DiseaseService diseaseService;

    public DiseaseController(DiseaseService diseaseService) {
        log.info("Inside DiseaseController");
        this.diseaseService = diseaseService;
    }

    @PostMapping
    public ResponseEntity<Disease> addDisease(@PathVariable UUID visitUUID, HttpServletRequest request, @RequestBody DiseaseDTO diseaseDTO){
        log.info("Inside DiseaseController addDisease() visitUUID diseaseDTO",visitUUID,diseaseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(diseaseService.addDisease(visitUUID, diseaseDTO));
    }

    @DeleteMapping(value = "/{diseaseUUID}")
    public void removeDisease(@PathVariable UUID visitUUID, @PathVariable UUID diseaseUUID, HttpServletRequest request){
        log.info("Inside DiseaseController removeDisease() visitUUID diseaseUUID",visitUUID,diseaseUUID);
        diseaseService.removeDisease(diseaseUUID);
        log.info("Disease deleted successfully ");
    }
}
