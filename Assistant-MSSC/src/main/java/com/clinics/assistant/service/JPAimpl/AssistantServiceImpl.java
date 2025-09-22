package com.clinics.assistant.service.JPAimpl;
import com.clinics.assistant.model.Assistant;
import com.clinics.assistant.repositorie.AssistantRepository;
import com.clinics.assistant.service.AssistantService;
import com.clinics.common.DTO.request.inner.EditUserDTO;
import com.clinics.common.DTO.request.outer.*;
import com.clinics.common.DTO.request.outer.doctor.EditAssistantDTO;
import com.clinics.common.DTO.request.outer.doctor.RegisterAssistantDTO;
import com.clinics.common.DTO.response.outer.*;
import com.clinics.common.security.JwtProperties;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import javax.servlet.http.HttpServletRequest;
import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Transactional  //todo https://dzone.com/articles/how-does-spring-transactional
@Service
public class AssistantServiceImpl implements AssistantService {


    final private AssistantRepository assistantRepository;
    final private ModelMapper modelMapper;
    final private RestTemplate restTemplate;
    final private Environment environment; //todo we will use this after set up config mssc

    public AssistantServiceImpl(
            AssistantRepository assistantRepository,
            ModelMapper modelMapper,
            RestTemplate restTemplate,
            Environment environment) {
        this.assistantRepository = assistantRepository;
        this.modelMapper = modelMapper;
        this.restTemplate = restTemplate;
        this.environment = environment;
        this.modelMapper.createTypeMap(Assistant.class, AssistantResponseDTO.class);

        log.info("AssistantServiceImpl initialized");
    }

    @Override
    public List<AssistantResponseDTO> getAllDTO() {
          return assistantRepository
                .findAll()
                .stream()
                .map(doctor -> modelMapper.map(doctor, AssistantResponseDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public AssistantResponseDTO getDTOByUUID(UUID assistantUUID) {
        return modelMapper
                .map(assistantRepository
                        .findByAssistantUUID(assistantUUID)
                        .orElseThrow(NoSuchElementException::new), AssistantResponseDTO.class);
    }

    @Override
    public Assistant getByUUID(UUID assistantUUID) {
        log.info("Fetching assistant entity by UUID: {}", assistantUUID);
        var optionalAssistant = assistantRepository.findByAssistantUUID(assistantUUID);
        log.info("assistant entity found: {}", optionalAssistant.isPresent());
        if (optionalAssistant.isEmpty()) {
            log.error("Assistant not found in system: {}", assistantUUID);
            throw new NoSuchElementException(String.format("No such assistant in system %s", assistantUUID));
        }
        log.debug("Assistant found: {}", optionalAssistant.get().getAssistantUUID());
        return optionalAssistant.get();
    }

    @Override
    public AssistantResponseDTO save(RegisterAssistantDTO registerAssistantDTO, HttpServletRequest request) {

        System.out.println("Inside save method");
        var assistant = modelMapper.map(registerAssistantDTO, Assistant.class);
//		doctorRepository.save(doctor);
        log.info("Saving new Assistant: {}", registerAssistantDTO.getAssistantUUID());
        String uri = String.format("http://auth/auth/users/%s", registerAssistantDTO.getAssistantUUID());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JwtProperties.AUTHORIZATION_HEADER, request.getHeader(JwtProperties.AUTHORIZATION_HEADER));
        HttpEntity<String> requestFromAssistant = new HttpEntity<>( httpHeaders);  //todo make this better, Void ?
        try {
            log.debug("Sending request to AUTH service to verify/create user:{} ", registerAssistantDTO.getAssistantUUID());
            ResponseEntity<Void> responseFromAuth = restTemplate.exchange(uri, HttpMethod.PUT, requestFromAssistant, Void.class);  //todo remove conmpletely response from Auth ?
            System.out.println("Response from AUTH service: " + responseFromAuth.getBody());
            log.info("User verified/created in AUTH service for assistant {}", registerAssistantDTO.getAssistantUUID());
        } catch (Exception e) {
            log.error("Failed to verify/create assistant in AUTH service:{} ", registerAssistantDTO.getAssistantUUID(), e);
            throw new NoSuchElementException("There is no (dev free) such doctor in AUTH");
        }
        System.out.println(assistant);
         assistant = modelMapper.map(registerAssistantDTO, Assistant.class);
        assistantRepository.save(assistant);
        log.info("Assistant saved locally with UUID: {}", assistant.getAssistantUUID());
        return modelMapper.map(assistant, AssistantResponseDTO.class);
    }

    @Override
    public void edit(EditAssistantDTO editAssistantDTO, UUID uuid, HttpServletRequest request) {
        log.info("Editing Assistant: ", uuid);
        String uri = String.format("http://auth/auth/users/%s", uuid);
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(JwtProperties.AUTHORIZATION_HEADER, request.getHeader(JwtProperties.AUTHORIZATION_HEADER));
        if (editAssistantDTO.getPassword() != null || editAssistantDTO.getEmail() != null) {
            EditUserDTO editUserDTO = modelMapper.map(editAssistantDTO, EditUserDTO.class);
            HttpEntity<EditUserDTO> httpEntity = new HttpEntity<>(editUserDTO, httpHeaders);
            log.debug("Sending PATCH request to AUTH for user data update: {}", uuid);
            restTemplate.exchange(uri, HttpMethod.PATCH, httpEntity, Void.class);
            log.info("User credentials updated in AUTH service for assistant {} ", uuid);
        }
        if (assistantRepository.existsByAssistantUUID(uuid)) {
            var assistantToEdit = assistantRepository.findByAssistantUUID(uuid).get();
            modelMapper.map(editAssistantDTO, assistantToEdit);
            assistantRepository.save(assistantToEdit);
            log.info("Assistant updated locally with UUID: {}", uuid);
        }
        log.warn("Assistant with UUID  not found locally for editing {}", uuid);
    }

    @Override
    public void delete(UUID uuid) {
        log.info("Deleting Assistant: {}", uuid);
        String uri = String.format("http://auth/auth/users/%s", uuid);
        restTemplate.delete(uri);
        log.info("Assistant user in AUTH service for assistant {} ", uuid);
        assistantRepository.deleteByAssistantUUID(uuid);
        log.info("Deleted assistant locally with UUID: {}", uuid);
    }

    /*private Converter<Assistant, AssisantResponseDTO> getConverterAssistantDTO() {
        Converter<Assistant, DoctorResponseDTO> converter = new Converter<>() {
            @Override
            public AssisantResponseDTO convert(MappingContext<Assistant, AssisantResponseDTO> context) {
                Collection<Calendar> calendars = context.getSource().getCalendars();
                if(calendars == null) {
                    log.debug("Doctor has no calendars", context.getSource().getAssistantUUID());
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
    }*/

    /*public List<AssistantResponseDTO> getAllDTO(){
        log.info("Fetching all doctors");
        return assistantRepository
                .findAll()
                .stream()
                .map(doctor -> modelMapper.map(doctor, DoctorResponseDTO.class))
                .collect(Collectors.toList());
    }

    public AssistantResponseDTO getDTOByUUID(UUID doctorUUID) {
        log.info("Fetching doctor DTO by UUID: {}", doctorUUID);
        return modelMapper
                .map(assistantRepository
                        .findByDoctorUUID(doctorUUID)
                        .orElseThrow(NoSuchElementException::new), DoctorResponseDTO.class);
    }

    public Assistant getByUUID(UUID doctorUUID) {
        log.info("Fetching doctor entity by UUID: {}", doctorUUID);
        var optionalDoctor = assistantRepository.findByDoctorUUID(doctorUUID);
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
        assistantRepository.save(doctor);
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
        if (assistantRepository.existsByDoctorUUID(uuid)) {
            var doctorToEdit = assistantRepository.findByDoctorUUID(uuid).get();
            modelMapper.map(editDoctorDTO, doctorToEdit);
            assistantRepository.save(doctorToEdit);
            log.info("Doctor updated locally with UUID: ", uuid);
        }
        log.warn("Doctor with UUID  not found locally for editing", uuid);
    }

    public void delete(UUID uuid) {
        log.info("Deleting doctor: ", uuid);
        String uri = String.format("http://auth/auth/users/%s", uuid);
        restTemplate.delete(uri);
        log.info("Deleted user in AUTH service for doctor ", uuid);
        assistantRepository.deleteByDoctorUUID(uuid);
        log.info("Deleted doctor locally with UUID: ", uuid);
    }

    private Converter<Assistant, DoctorResponseDTO> getConverterDoctorIntoDTO() {
        Converter<Assistant, DoctorResponseDTO> converter = new Converter<>() {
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
    }*/


}
