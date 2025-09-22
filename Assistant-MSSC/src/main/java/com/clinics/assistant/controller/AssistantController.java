package com.clinics.assistant.controller;

import com.clinics.assistant.service.JPAimpl.AssistantServiceImpl;
import com.clinics.common.DTO.request.outer.doctor.EditAssistantDTO;
import com.clinics.common.DTO.request.outer.doctor.RegisterAssistantDTO;
import com.clinics.common.DTO.response.outer.AssistantResponseDTO;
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
@RequestMapping(value = "/assistant")
public class AssistantController {

	final AssistantServiceImpl assistantServiceImpl;
	final RestTemplate restTemplate;

	public AssistantController(AssistantServiceImpl doctorServiceImpl, RestTemplate restTemplate) {
		this.assistantServiceImpl = doctorServiceImpl;
		this.restTemplate = restTemplate;
        log.info("Inside AssistantController ");
	}

	@GetMapping
	public ResponseEntity<List<AssistantResponseDTO>> get(){
		return ResponseEntity.ok().body(assistantServiceImpl.getAllDTO());
	}

	@GetMapping(path = "/{assistantUUID}")
	public ResponseEntity<AssistantResponseDTO> getByUUID(
			@PathVariable UUID assistantUUID){
        log.info("Inside AssistantController getByUUID {}",assistantUUID);
		return ResponseEntity.ok().body(assistantServiceImpl.getDTOByUUID(assistantUUID));
	}

	@PostMapping
	public ResponseEntity<AssistantResponseDTO> add(
			@Valid @RequestBody RegisterAssistantDTO registerAssistantDTO,
			HttpServletRequest request) {
        log.info("Inside AssistantController add()  registerDoctorDTO , request {}",registerAssistantDTO,request);
		return ResponseEntity.status(HttpStatus.CREATED).body(assistantServiceImpl.save(registerAssistantDTO, request));
	}

	@PatchMapping(path = "/{assistantUUID}")
	public ResponseEntity<Void> edit(
            @Valid @RequestBody EditAssistantDTO editAssistantDTO,
            @PathVariable UUID assistantUUID,
            HttpServletRequest request) {
        log.info("Inside AssistantController edit()  EditDoctorDTO,doctorUUID , request {}",editAssistantDTO,assistantUUID,request);
        assistantServiceImpl.edit(editAssistantDTO, assistantUUID, request);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping(path = "/{assistantUUID}")
	public ResponseEntity<Void> delete(
			@PathVariable UUID assistantUUID) {

        log.info("Inside AssistantController delete()  assistantUUID {}" , assistantUUID);
        assistantServiceImpl.delete(assistantUUID);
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
}