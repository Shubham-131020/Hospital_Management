package com.clinics.doctors.ui.controller;

import com.clinics.common.DTO.request.outer.doctor.CalendarDTO;
import com.clinics.common.DTO.response.outer.CalendarResponseDTO;
import com.clinics.doctors.ui.service.JPAimpl.CalendarServiceImpl;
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
@RequestMapping(value = "/doctors/{doctorUUID}/calendars")
public class DoctorCalendarController {

	final private CalendarServiceImpl calendarServiceImpl;

	public DoctorCalendarController(
			CalendarServiceImpl calendarServiceImpl){
		this.calendarServiceImpl = calendarServiceImpl;
        log.info("inside DoctorCalendarController .");
	}

	@GetMapping
	public ResponseEntity<List<CalendarResponseDTO>> getALLDoctorCalendars(
			@PathVariable UUID doctorUUID){
        log.info("inside DoctorCalendarController getALLDoctorCalendars() doctorUUID", doctorUUID);
		return ResponseEntity.ok().body(calendarServiceImpl.getAllDoctorCalendarsDTO(doctorUUID));
	}

	@GetMapping(value = "/{calendarUUID}")
	public ResponseEntity<CalendarResponseDTO> getDoctorCalendar(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID){
        log.info("inside DoctorCalendarController getDoctorCalendar() doctorUUID,calendarUUID", doctorUUID,calendarUUID);
		return ResponseEntity.ok().body(calendarServiceImpl.getDoctorCalendarDTO(doctorUUID, calendarUUID));
	}

	@PostMapping
	public ResponseEntity<CalendarResponseDTO> addCalendarIntoDoctor(
			@Valid @RequestBody CalendarDTO calendarDTO,
			@PathVariable UUID doctorUUID) {
        log.info("inside DoctorCalendarController addCalendarIntoDoctor() calendarDTO doctorUUID,calendarUUID",calendarDTO ,doctorUUID);
		return ResponseEntity.status(HttpStatus.CREATED).body(calendarServiceImpl.saveMedicalUniteIntoDoctorCalendar(doctorUUID, calendarDTO));
	}

	@PatchMapping(value = "/{calendarUUID}")
	public ResponseEntity<Void> editDoctorCalendar(
			@Valid @RequestBody CalendarDTO calendarDTO,
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID) {
        log.info("inside DoctorCalendarController editDoctorCalendar() calendarDTO doctorUUID,calendarUUID",calendarDTO ,doctorUUID,calendarUUID);
		calendarServiceImpl.editCalendar(doctorUUID, calendarUUID, calendarDTO);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping(value = "/{calendarUUID}")
	public ResponseEntity<Void> deleteDoctorCalendar(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID) {
        log.info("inside DoctorCalendarController deleteDoctorCalendar()  doctorUUID,calendarUUID" ,doctorUUID,calendarUUID);
		calendarServiceImpl.deleteDoctorCalendar(doctorUUID, calendarUUID);
		return ResponseEntity.ok().build();
	}

	@PostMapping(value = "/{calendarUUID}/medical-unites/{medicalUniteUUID}")
	public ResponseEntity<CalendarResponseDTO> addMedicalUniteIntoCalendar(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID medicalUniteUUID) {
        log.info("inside DoctorCalendarController addMedicalUniteIntoCalendar()  doctorUUID,calendarUUID,medicalUniteUUID" ,doctorUUID,calendarUUID,medicalUniteUUID);
		return ResponseEntity.status(HttpStatus.CREATED).body(calendarServiceImpl.saveMedicalUniteIntoDoctorCalendar(doctorUUID, calendarUUID, medicalUniteUUID));
	}

	@PatchMapping(value = "/{calendarUUID}/medical-unites/{medicalUniteUUID}")
	public ResponseEntity<CalendarResponseDTO> editCalendarMedicalUnite(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID medicalUniteUUID) {
        log.info("inside DoctorCalendarController editCalendarMedicalUnite()  doctorUUID,calendarUUID,medicalUniteUUID" ,doctorUUID,calendarUUID,medicalUniteUUID);
		calendarServiceImpl.editCalendarMedicalUnite(doctorUUID, calendarUUID, medicalUniteUUID);
		return ResponseEntity.ok().build();
	}

	@DeleteMapping(value = "/{calendarUUID}/medical-unites/{medicalUniteUUID}")
	public ResponseEntity<CalendarResponseDTO> deleteMedicalUniteFromCalendar(
			@PathVariable UUID doctorUUID,
			@PathVariable UUID calendarUUID,
			@PathVariable UUID medicalUniteUUID) {

        log.info("inside DoctorCalendarController deleteMedicalUniteFromCalendar()  doctorUUID,calendarUUID,medicalUniteUUID" ,doctorUUID,calendarUUID,medicalUniteUUID);
		calendarServiceImpl.removeMedicalUniteFromCalendar(doctorUUID, calendarUUID, medicalUniteUUID);
		return ResponseEntity.ok().build();
	}
}
