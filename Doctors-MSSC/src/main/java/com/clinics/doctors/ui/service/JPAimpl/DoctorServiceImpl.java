package com.clinics.doctors.ui.service.JPAimpl;

import com.clinics.common.DTO.request.outer.doctor.EditDoctorDTO;
import com.clinics.common.DTO.request.inner.EditUserDTO;
import com.clinics.common.DTO.request.outer.doctor.RegisterDoctorDTO;
import com.clinics.common.DTO.response.outer.DoctorResponseDTO;
import com.clinics.common.security.JwtProperties;
import com.clinics.doctors.data.model.Calendar;
import com.clinics.doctors.data.model.Doctor;
import com.clinics.doctors.data.repositorie.DoctorRepository;
import com.clinics.doctors.ui.service.DoctorService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.spi.MappingContext;
import org.springframework.core.env.Environment;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
//import springfox.documentation.swagger2.mappers.ModelMapper;

import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@Transactional  //todo https://dzone.com/articles/how-does-spring-transactional
@Service
public class DoctorServiceImpl implements DoctorService {

	final private DoctorRepository doctorRepository;
	final private ModelMapper modelMapper;
	final private RestTemplate restTemplate;
	final private Environment environment; //todo we will use this after set up config mssc

	public DoctorServiceImpl(
			DoctorRepository doctorRepository,
			ModelMapper modelMapper,
			RestTemplate restTemplate,
			Environment environment) {
		this.doctorRepository = doctorRepository;
		this.modelMapper = modelMapper;
		this.restTemplate = restTemplate;
		this.environment = environment;
		this.modelMapper.createTypeMap(Doctor.class, DoctorResponseDTO.class).setPostConverter(getConverterDoctorIntoDTO());

        log.info("DoctorServiceImpl initialized");
	}

	public List<DoctorResponseDTO> getAllDTO(){
        log.info("Fetching all doctors");
		return doctorRepository
				.findAll()
				.stream()
				.map(doctor -> modelMapper.map(doctor, DoctorResponseDTO.class))
				.collect(Collectors.toList());
	}

	public DoctorResponseDTO getDTOByUUID(UUID doctorUUID) {
        log.info("Fetching doctor DTO by UUID: {}", doctorUUID);
		return modelMapper
				.map(doctorRepository
						.findByDoctorUUID(doctorUUID)
						.orElseThrow(NoSuchElementException::new), DoctorResponseDTO.class);
	}

	public Doctor getByUUID(UUID doctorUUID) {
        log.info("Fetching doctor entity by UUID: {}", doctorUUID);
		var optionalDoctor = doctorRepository.findByDoctorUUID(doctorUUID);
        log.info("Doctor entity found: {}", optionalDoctor.isPresent());
		if (optionalDoctor.isEmpty()) {
            log.error("Doctor not found in system: {}", doctorUUID);
			throw new NoSuchElementException(String.format("No such doctor in system %s", doctorUUID));
		}
        log.debug("Doctor found: {}", optionalDoctor.get().getDoctorUUID());
		return optionalDoctor.get();
	}

	public DoctorResponseDTO save(RegisterDoctorDTO registerDoctorDTO, HttpServletRequest request) {
		//todo we have decide what way we go, here or set up rabbit or kafka
		//todo https://dzone.com/articles/synchronous-kafka-using-spring-request-reply-1
		//todo https://springbootdev.com/2017/11/12/spring-amqp-rabbitmq-topic-exchange-example-part-1-producer-application/
//		var doctor = modelMapper.map(registerDoctorDTO, Doctor.class);
//		doctorRepository.save(doctor);
        log.info("Saving new doctor: ", registerDoctorDTO.getDoctorUUID());
		String uri = String.format("http://auth/auth/users/%s", registerDoctorDTO.getDoctorUUID());
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.add(JwtProperties.AUTHORIZATION_HEADER, request.getHeader(JwtProperties.AUTHORIZATION_HEADER));
		HttpEntity<String> requestFromDoctor = new HttpEntity<>("Empty Request", httpHeaders);  //todo make this better, Void ?
		try {
            log.debug("Sending request to AUTH service to verify/create user: ", registerDoctorDTO.getDoctorUUID());
			ResponseEntity<Void> responseFromAuth = restTemplate.exchange(uri, HttpMethod.PUT, requestFromDoctor, Void.class);  //todo remove conmpletely response from Auth ?
            log.info("User verified/created in AUTH service for doctor ", registerDoctorDTO.getDoctorUUID());
		} catch (Exception e) {
            log.error("Failed to verify/create doctor in AUTH service: ", registerDoctorDTO.getDoctorUUID(), e);
			throw new NoSuchElementException("There is no (dev free) such doctor in AUTH");
		}
		var doctor = modelMapper.map(registerDoctorDTO, Doctor.class);
		doctorRepository.save(doctor);
        log.info("Doctor saved locally with UUID: ", doctor.getDoctorUUID());
		return modelMapper.map(doctor, DoctorResponseDTO.class);
	}

	public void edit(EditDoctorDTO editDoctorDTO, UUID uuid, HttpServletRequest request) {
        log.info("Editing doctor: ", uuid);
		String uri = String.format("http://auth/auth/users/%s", uuid);
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.add(JwtProperties.AUTHORIZATION_HEADER, request.getHeader(JwtProperties.AUTHORIZATION_HEADER));
		if (editDoctorDTO.getPassword() != null || editDoctorDTO.getEmail() != null) {
			EditUserDTO editUserDTO = modelMapper.map(editDoctorDTO, EditUserDTO.class);
			HttpEntity<EditUserDTO> httpEntity = new HttpEntity<>(editUserDTO, httpHeaders);
            log.debug("Sending PATCH request to AUTH for user data update: ", uuid);
			restTemplate.exchange(uri, HttpMethod.PATCH, httpEntity, Void.class);
            log.info("User credentials updated in AUTH service for doctor ", uuid);
		}
		if (doctorRepository.existsByDoctorUUID(uuid)) {
			var doctorToEdit = doctorRepository.findByDoctorUUID(uuid).get();
			modelMapper.map(editDoctorDTO, doctorToEdit);
			doctorRepository.save(doctorToEdit);
            log.info("Doctor updated locally with UUID: ", uuid);
		}
        log.warn("Doctor with UUID  not found locally for editing", uuid);
	}

	public void delete(UUID uuid) {
        log.info("Deleting doctor: ", uuid);
		String uri = String.format("http://auth/auth/users/%s", uuid);
		restTemplate.delete(uri);
        log.info("Deleted user in AUTH service for doctor ", uuid);
		doctorRepository.deleteByDoctorUUID(uuid);
        log.info("Deleted doctor locally with UUID: ", uuid);
	}

	private Converter<Doctor, DoctorResponseDTO> getConverterDoctorIntoDTO() {
		Converter<Doctor, DoctorResponseDTO> converter = new Converter<>() {
			@Override
			public DoctorResponseDTO convert(MappingContext<Doctor, DoctorResponseDTO> context) {
				Collection<Calendar> calendars = context.getSource().getCalendars();
				if(calendars == null) {
                    log.debug("Doctor has no calendars", context.getSource().getDoctorUUID());
                    return context.getDestination();}
				context
						.getDestination()
						.setCalendarsUUID(calendars
								.stream()
								.map(Calendar::getCalendarUUID)
								.collect(Collectors.toList()));

				return context.getDestination();
			}
		};
		return converter;
	}
}


