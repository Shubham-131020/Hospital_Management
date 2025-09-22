package com.clinics.doctors.ui.controller;

import com.clinics.common.DTO.request.outer.doctor.AppointmentDTO;
import com.clinics.common.DTO.response.outer.AppointmentResponseDTO;
import com.clinics.doctors.ui.service.JPAimpl.AppointmentServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;
@Slf4j
@Controller
@RequestMapping(value = "/doctors/{doctorUUID}/calendars/{calendarUUID}/appointments")
public class DoctorAppointmentController {

	final private AppointmentServiceImpl appointmentServiceImpl;

	public DoctorAppointmentController(
			AppointmentServiceImpl appointmentServiceImpl) {
		this.appointmentServiceImpl = appointmentServiceImpl;
        log.info("Inside DoctorAppointmentController ");
	}

	@GetMapping
	public ResponseEntity<List<AppointmentResponseDTO>> getAllCalendarAppointments(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID){
        log.info("Inside DoctorAppointmentController getAllCalendarAppointments doctorUUID ,calendarUUID", doctorUUID, calendarUUID);
		return ResponseEntity.ok().body(appointmentServiceImpl.getAllDoctorAppointments(doctorUUID, calendarUUID));
	}

	@GetMapping(value = "/{appointmentUUID}")
	public ResponseEntity<AppointmentResponseDTO> getCalendarAppointment(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID appointmentUUID){
        log.info("Inside DoctorAppointmentController getCalendarAppointment doctorUUID, calendarUUID ,appointmentUUID", doctorUUID, calendarUUID, appointmentUUID);
		return ResponseEntity.ok().body(appointmentServiceImpl.getDoctorAppointment(doctorUUID, calendarUUID, appointmentUUID));
	}

	@PostMapping
	public ResponseEntity<AppointmentResponseDTO> addAppointmentIntoCalendar(
			@Valid @RequestBody AppointmentDTO appointmentDTO,
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID){
        log.info("Inside DoctorAppointmentController addAppointmentIntoCalendar doctorUUID, calendarUUID ,appointmentDTO", doctorUUID, calendarUUID, appointmentDTO);
		return ResponseEntity.status(HttpStatus.CREATED).body(appointmentServiceImpl.saveAppointment(doctorUUID, calendarUUID, appointmentDTO));
	}

	@PostMapping(value = "/multiple")
	public ResponseEntity<List<AppointmentResponseDTO>> addListAppointmentsIntoCalendar(
			@Valid @RequestBody List<AppointmentDTO> addEditAppointmentsDTO,
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID){
        log.info("Inside DoctorAppointmentController addListAppointmentsIntoCalendar addEditAppointmentsDTO, doctorUUID, calendarUUID ,appointmentDTO",addEditAppointmentsDTO, doctorUUID, calendarUUID);
		return ResponseEntity.status(HttpStatus.CREATED).body(appointmentServiceImpl.saveAppointments(doctorUUID, calendarUUID, addEditAppointmentsDTO));
	}

	@PatchMapping(value = "/{appointmentUUID}")
	public ResponseEntity<Void> editCalendarAppointment(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID appointmentUUID,
			@Valid @RequestBody AppointmentDTO appointmentDTO){
        log.info("Inside DoctorAppointmentController editCalendarAppointment  doctorUUID, calendarUUID ,appointmentDTO appointmentUUID", doctorUUID, calendarUUID,appointmentDTO,appointmentUUID);
		appointmentServiceImpl.editAppointment(doctorUUID, calendarUUID, appointmentUUID, appointmentDTO);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping(value = "/{appointmentUUID}")
	public ResponseEntity<Void> deleteCalendarAppointment(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID appointmentUUID){
        log.info("Inside DoctorAppointmentController editCalendarAppointment  doctorUUID, calendarUUID  appointmentUUID", doctorUUID, calendarUUID,appointmentUUID);
		appointmentServiceImpl.deleteAppointment(doctorUUID, calendarUUID, appointmentUUID);
		return ResponseEntity.ok().build();
	}
}
