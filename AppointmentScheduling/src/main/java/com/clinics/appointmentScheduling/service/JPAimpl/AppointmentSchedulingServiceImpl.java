package com.clinics.appointmentScheduling.service.JPAimpl;

import com.clinics.appointmentScheduling.model.Appointment;
import com.clinics.appointmentScheduling.repositorie.AppointmentRepository;
import com.clinics.appointmentScheduling.service.AppointmentSchedulingService;
import com.clinics.common.DTO.request.outer.doctor.AppointmentDTO;
import com.clinics.common.DTO.response.outer.AppointmentResponseDTO;
import com.clinics.common.DTO.response.outer.AssistantResponseDTO;
import com.clinics.common.security.JwtProperties;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Transactional  //todo https://dzone.com/articles/how-does-spring-transactional
@Service
public class AppointmentSchedulingServiceImpl implements AppointmentSchedulingService {


    final private AppointmentRepository appointmentRepository;
    final private ModelMapper modelMapper;
    final private RestTemplate restTemplate;
  //  final private Environment environment; //todo we will use this after set up config mssc

    public AppointmentSchedulingServiceImpl(
            AppointmentRepository appointmentRepository,
            ModelMapper modelMapper,
            RestTemplate restTemplate) {
        this.appointmentRepository = appointmentRepository;
        this.modelMapper = modelMapper;
        this.restTemplate = restTemplate;

        this.modelMapper.createTypeMap(Appointment.class, AssistantResponseDTO.class);

        log.info("AssistantServiceImpl initialized");
    }

    @Override
    public List<AppointmentResponseDTO> getAllDTO() {
          return appointmentRepository
                .findAll()
                .stream()
                .map(doctor -> modelMapper.map(doctor, AppointmentResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public AppointmentResponseDTO getDTOByUUID(UUID appointmentUUID) {
        return modelMapper
                .map(appointmentRepository
                        .findByAppointmentUUID(appointmentUUID)
                        .orElseThrow(NoSuchElementException::new), AppointmentResponseDTO.class);
    }

    @Override
    public Appointment getByUUID(UUID appointmentUUID) {
        log.info("Fetching assistant entity by UUID: {}", appointmentUUID);
        var optionalAssistant = appointmentRepository.findByAppointmentUUID(appointmentUUID);
        log.info("assistant entity found: {}", optionalAssistant.isPresent());
        if (optionalAssistant.isEmpty()) {
            log.error("Assistant not found in system: {}", appointmentUUID);
            throw new NoSuchElementException(String.format("No such assistant in system %s", appointmentUUID));
        }
        log.debug("Assistant found: {}", optionalAssistant.get().getAppointmentUUID());
        return optionalAssistant.get();
    }

    @Override
    public AppointmentResponseDTO save(AppointmentDTO registerAppointmentDTO, HttpServletRequest request) {

        System.out.println("Inside save method");
        var appointment = modelMapper.map(registerAppointmentDTO, Appointment.class);
        appointment.setAppointmentUUID(UUID.randomUUID());
//		doctorRepository.save(doctor);
        log.info("Saving new Assistant: {}", appointment.getAppointmentUUID());
//        String uri = String.format("http://auth/auth/users/%s", registerAppointmentDTO.getAppointmentUUID());
//        HttpHeaders httpHeaders = new HttpHeaders();
//        httpHeaders.add(JwtProperties.AUTHORIZATION_HEADER, request.getHeader(JwtProperties.AUTHORIZATION_HEADER));
//        HttpEntity<String> requestFromAssistant = new HttpEntity<>( httpHeaders);  //todo make this better, Void ?
//        try {
//            log.debug("Sending request to AUTH service to verify/create user:{} ", registerAppointmentDTO.getAppointmentUUID());
//            ResponseEntity<Void> responseFromAuth = restTemplate.exchange(uri, HttpMethod.PUT, requestFromAssistant, Void.class);  //todo remove conmpletely response from Auth ?
//            System.out.println("Response from AUTH service: " + responseFromAuth.getBody());
//            log.info("User verified/created in AUTH service for assistant {}", registerAppointmentDTO.getAppointmentUUID());
//        } catch (Exception e) {
//            log.error("Failed to verify/create assistant in AUTH service:{} ", registerAppointmentDTO.getAppointmentUUID(), e);
//            throw new NoSuchElementException("There is no (dev free) such doctor in AUTH");
//        }
        System.out.println(appointment);
//        appointment = modelMapper.map(registerAppointmentDTO, Appointment.class);
        appointmentRepository.save(appointment);
        log.info("Assistant saved locally with UUID: {}", appointment.getAppointmentUUID());
        return modelMapper.map(appointment, AppointmentResponseDTO.class);
    }

    @Override
    public void delete(UUID uuid) {
        log.info("Deleting Assistant: {}", uuid);
        String uri = String.format("http://auth/auth/users/%s", uuid);
        restTemplate.delete(uri);
        log.info("Assistant user in AUTH service for assistant {} ", uuid);
        appointmentRepository.deleteByAppointmentUUID(uuid);
        log.info("Deleted assistant locally with UUID: {}", uuid);
    }

    @Override
    public List<Appointment> getAppointmentByPatientId(UUID patientUUID) {
        return appointmentRepository.findByPatientUUID(patientUUID);
    }

    @Override
    public List<Appointment> getAppointmentByDoctorId(UUID doctorUUID) {
        return appointmentRepository.findByDoctorUUID(doctorUUID);
    }

}
