package com.clinics.doctors.ui.service.JPAimpl;
import com.clinics.common.DTO.response.outer.MedicalUnitResponseDTO;
import com.clinics.doctors.data.repositorie.DoctorRepository;
import com.clinics.doctors.ui.service.DoctorMedicalUnitClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.transaction.Transactional;
import javax.validation.ValidationException;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@Transactional
@Service
public class DoctorMedicalUnitClientImpl implements DoctorMedicalUnitClient {

	final private DoctorRepository doctorRepository;
	final private DoctorServiceImpl doctorServiceImpl;
	final private RestTemplate restTemplate;

	public DoctorMedicalUnitClientImpl(
			DoctorRepository doctorRepository,
			DoctorServiceImpl doctorServiceImpl,
			RestTemplate restTemplate) {
		this.doctorRepository = doctorRepository;
		this.doctorServiceImpl = doctorServiceImpl;
		this.restTemplate = restTemplate;
        log.info("DoctorMedicalUnitClientImpl initialized");
	}

	public List<MedicalUnitResponseDTO> getAll(UUID doctorUUID) {

        log.info("Fetching all medical units for doctorUUID: {}", doctorUUID);
		return doctorServiceImpl
				.getByUUID(doctorUUID)
				.getMedicalUnitsUUID()
				.stream()
				.map(this::getMedicalUnitResponseDTO)
				.collect(Collectors.toList());
	}

	public MedicalUnitResponseDTO get(UUID doctorUUID, UUID medicalUnitUUID) {
        log.info("Fetching medical unit {} for doctor {}", medicalUnitUUID, doctorUUID);
		if (doctorServiceImpl
				.getByUUID(doctorUUID)
				.getMedicalUnitsUUID()
				.stream()
				.noneMatch(uuid -> uuid.equals(medicalUnitUUID))) {
            log.warn("Doctor {} does not have medical unit {}", doctorUUID, medicalUnitUUID);
			throw new NoSuchElementException("Doctor doesn't have such medical unit");
		}
		return getMedicalUnitResponseDTO(medicalUnitUUID);
	}

	public MedicalUnitResponseDTO save(UUID medicalUnitUUID, UUID doctorUUID) {
        log.info("Saving medical unit {} to doctor {}", medicalUnitUUID, doctorUUID);
		var medicalUnit = getMedicalUnitResponseDTO(medicalUnitUUID);
        log.info("got medical unit {}", medicalUnit);
		var doctor = doctorServiceImpl.getByUUID(doctorUUID);
        log.info("doctor got {}", doctor);
		var doctorMedicalUnites = doctor.getMedicalUnitsUUID();
        log.info("doctorMedicalUnites {}", doctorMedicalUnites);
		if (doctorMedicalUnites.stream().anyMatch(uuid -> uuid.equals(medicalUnitUUID))) {
            log.warn("Doctor medical unit {} already exists", medicalUnit);
			throw new ValidationException("Doctor already have such medical unit");
		}
		doctorMedicalUnites.add(medicalUnitUUID);
		doctorRepository.save(doctor);
        log.info("Doctor medical unit {} saved", medicalUnit);
		return medicalUnit;
	}

	public void delete(UUID doctorUUID, UUID medicalUnitUUID) {
		getMedicalUnitResponseDTO(medicalUnitUUID);
		var doctor = doctorServiceImpl.getByUUID(doctorUUID);
        log.info("doctor got {}", doctor);
		var doctorMedicalUnites = doctor.getMedicalUnitsUUID();
        log.info("doctorMedicalUnites {}", doctorMedicalUnites);
		if (doctorMedicalUnites.stream().noneMatch(uuid -> uuid.equals(medicalUnitUUID))) {
            log.warn("Doctor medical unit {} does not exist", medicalUnitUUID);
			throw new ValidationException("Doctor doesn't have such medical unit");
		}
		doctorMedicalUnites.remove(medicalUnitUUID);
		doctorRepository.save(doctor);
        log.info("Doctor medical unit {} deleted", medicalUnitUUID);
	}

	public MedicalUnitResponseDTO getMedicalUnitResponseDTO(UUID medicalUnitUUID) {
        log.info("Fetching medical unit {}", medicalUnitUUID);
		var medicalUnit = restTemplate
				.getForObject("http://medical-units-mssc/medical-units/" + medicalUnitUUID,
						MedicalUnitResponseDTO.class);
		if(medicalUnit == null){
            log.warn("medical unit {} not found", medicalUnitUUID);
			throw new NoSuchElementException("No such medical unit");}
		return medicalUnit;
	}
}
