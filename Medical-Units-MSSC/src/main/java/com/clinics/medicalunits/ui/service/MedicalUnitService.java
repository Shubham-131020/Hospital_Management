package com.clinics.medicalunits.ui.service;

import com.clinics.common.DTO.request.outer.medicalUnit.RegisterMedicalUnitDTO;
import com.clinics.common.DTO.response.outer.MedicalUnitResponseDTO;
import com.clinics.medicalunits.data.model.MedicalUnit;
import com.clinics.medicalunits.data.repositorie.MedicalUnitRepository;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.transaction.Transactional;
import java.util.*;

@Transactional
@Slf4j
@Service
public class MedicalUnitService {

	final private MedicalUnitRepository medicalUnitRepository;
	final private ModelMapper modelMapper;
	final private RestTemplate restTemplate;
	final private Environment environment;

	public MedicalUnitService(
			MedicalUnitRepository medicalUnitRepository,
			ModelMapper modelMapper,
			RestTemplate restTemplate,
			Environment environment) {
		this.medicalUnitRepository = medicalUnitRepository;
		this.restTemplate = restTemplate;
		this.environment = environment;
		this.modelMapper = modelMapper;
        log.info("MedicalUnitService () ");
	}

	public List<MedicalUnitResponseDTO> getAll() {
        log.info("MedicalUnitController getAll() ", medicalUnitRepository.getAll());
		List<MedicalUnitResponseDTO> medicalUnitResponseDTOList = new LinkedList<>();
		for (var one :medicalUnitRepository.findAll()) {

			medicalUnitResponseDTOList.add(modelMapper.map(one, MedicalUnitResponseDTO.class));
		}
log.info("MedicalUnitController getAll() ", medicalUnitResponseDTOList);
		return medicalUnitResponseDTOList;
	}

	public MedicalUnitResponseDTO save(RegisterMedicalUnitDTO registerMedicalUnitDTO) {
        log.info("MedicalUnitController save() ", registerMedicalUnitDTO);
		var medicalUnit = modelMapper.map(registerMedicalUnitDTO, MedicalUnit.class);
		medicalUnit.setMedicalUnitUUID(UUID.randomUUID());
        log.info("MedicalUnitController save() with medicalUnit ", medicalUnit);
		return modelMapper.map(medicalUnitRepository.save(medicalUnit), MedicalUnitResponseDTO.class);
	}

	public MedicalUnitResponseDTO getByUUID(UUID medicalUnitUUID) {
        log.info("MedicalUnitController getByUUID() ", medicalUnitUUID);
		var medicalUnit = medicalUnitRepository.findByMedicalUnitUUID(medicalUnitUUID);
        log.info("MedicalUnitController getByUUID() got medical unit", medicalUnit);
		if (medicalUnit.isEmpty()) {
            log.info("MedicalUnitController getByUUID() got no medical unit");
			throw new NoSuchElementException("No such medial unit in system");
		}

		return modelMapper.map(medicalUnit.get(), MedicalUnitResponseDTO.class);
	}
}


