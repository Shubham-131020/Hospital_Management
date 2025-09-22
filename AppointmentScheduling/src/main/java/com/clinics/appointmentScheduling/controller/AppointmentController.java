package com.clinics.appointmentScheduling.controller;

import com.clinics.appointmentScheduling.model.Appointment;
import com.clinics.appointmentScheduling.service.JPAimpl.AppointmentSchedulingServiceImpl;
import com.clinics.common.DTO.request.outer.doctor.AppointmentDTO;
import com.clinics.common.DTO.response.outer.AppointmentResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@Slf4j
@Controller
@RequestMapping(value = "/appointments")
public class AppointmentController {

	final AppointmentSchedulingServiceImpl assistantServiceImpl;
	final RestTemplate restTemplate;

	public AppointmentController(AppointmentSchedulingServiceImpl assistantServiceImpl, RestTemplate restTemplate) {
		this.assistantServiceImpl = assistantServiceImpl;
		this.restTemplate = restTemplate;
        log.info("Inside AppointmentController ");
	}

	@GetMapping
	public ResponseEntity<List<AppointmentResponseDTO>> get(){
		return ResponseEntity.ok().body(assistantServiceImpl.getAllDTO());
	}

	@GetMapping(path = "/{appointmentUUID}")
	public ResponseEntity<AppointmentResponseDTO> getByUUID(
			@PathVariable UUID appointmentUUID){
        log.info("Inside AssistantController getByUUID {}",appointmentUUID);
		return ResponseEntity.ok().body(assistantServiceImpl.getDTOByUUID(appointmentUUID));
	}

	@PostMapping
	public ResponseEntity<AppointmentResponseDTO> add(
			@Valid @RequestBody AppointmentDTO AppointmentDTO,
			HttpServletRequest request) {
        log.info("Inside AssistantController add()  registerDoctorDTO , request {}",AppointmentDTO,request);
		return ResponseEntity.status(HttpStatus.CREATED).body(assistantServiceImpl.save(AppointmentDTO, request));
	}



	@DeleteMapping(path = "/{appointmentUUID}")
	public ResponseEntity<Void> delete(
			@PathVariable UUID appointmentUUID) {

        log.info("Inside AssistantController delete()  appointmentUUID {}" , appointmentUUID);
        assistantServiceImpl.delete(appointmentUUID);
		return ResponseEntity.ok().build();
	}

	@GetMapping(path = "/test")
	public ResponseEntity<String> getDefault(){
        log.info("Inside AssistantController getDefault() " );
		return ResponseEntity.ok().body("{\"message\":\"Hello world from doctor\"}");
	}

	@GetMapping(path = "/test/{text}")
	public ResponseEntity<String> getTestFromAuth(@PathVariable String text){
        log.info("Inside AssistantController getTestFromAuth() {}",text );
		return ResponseEntity.ok().body(restTemplate.getForObject("http://auth/auth/test/" + text, String.class));
	}

    @GetMapping(path = "doctor/{doctorUUID}")
    public ResponseEntity<List<Appointment>> getAppointmentsByDoctorUUID(
            @PathVariable UUID doctorUUID){
        log.info("Inside AssistantController getAppointmentsByDoctorUUID {}",doctorUUID);
        return ResponseEntity.ok().body(assistantServiceImpl.getAppointmentByDoctorId(doctorUUID));
    }

    @GetMapping(path = "patient/{patientUUID}")
    public ResponseEntity<List<Appointment>> getAppointmentsByPatientUUID(
            @PathVariable UUID patientUUID){
        log.info("Inside AssistantController getAppointmentsByDoctorUUID {}",patientUUID);
        return ResponseEntity.ok().body(assistantServiceImpl.getAppointmentByPatientId(patientUUID));
    }
}