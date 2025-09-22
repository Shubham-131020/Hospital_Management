package com.clinics.doctors.ui.service.JPAimpl;

import com.clinics.common.DTO.request.outer.doctor.CalendarDTO;
import com.clinics.common.DTO.response.outer.CalendarResponseDTO;
import com.clinics.doctors.data.model.Appointment;
import com.clinics.doctors.data.model.Calendar;
import com.clinics.doctors.data.repositorie.CalendarRepository;
import com.clinics.doctors.ui.service.CalendarService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.spi.MappingContext;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j
@Transactional
@Service
public class CalendarServiceImpl implements CalendarService {

	final private CalendarRepository calendarRepository;
	final private DoctorServiceImpl doctorServiceImpl;
	final private DoctorMedicalUnitClientImpl doctorMedicalUnitClientImpl;
	final private ModelMapper modelMapper;

	public CalendarServiceImpl(
			CalendarRepository calendarRepository,
			DoctorServiceImpl doctorServiceImpl,
			DoctorMedicalUnitClientImpl doctorMedicalUnitClientImpl,
			ModelMapper modelMapper) {
		this.calendarRepository = calendarRepository;
		this.doctorServiceImpl = doctorServiceImpl;
		this.doctorMedicalUnitClientImpl = doctorMedicalUnitClientImpl;
		this.modelMapper = modelMapper;
		modelMapper.createTypeMap(Calendar.class, CalendarResponseDTO.class).setPostConverter(getCalendarConverter());
        log.info("inside calendar service impl ");
	}

	public List<CalendarResponseDTO> getAllDoctorCalendarsDTO(UUID doctorUUID) {
        log.info("inside calendar service impl getAllDoctorCalendarsDTO ()doctorUUID {} ",doctorUUID);
		return calendarRepository
				.getCalendarsByDoctor_DoctorUUID(doctorUUID).stream()
				.map(doctor -> modelMapper.map(doctor, CalendarResponseDTO.class))
				.collect(Collectors.toList());
	}

	public CalendarResponseDTO getDoctorCalendarDTO(UUID doctorUUID, UUID calendarUUID) {
        log.info("inside calendar service impl getDoctorCalendarDTO () before db doctorUUID calendarUUID",doctorUUID,calendarUUID);
		var calendar = getDoctorCalendar(doctorUUID, calendarUUID);
        log.info("inside calendar service impl getDoctorCalendarDTO () after db call ",calendar);
		return modelMapper.map(calendar, CalendarResponseDTO.class);
	}

	public Calendar getCalendar(UUID calendarUUID) {
        log.info("inside calendar service impl getCalendar () before db call calendarUUID ",calendarUUID);
		var optionalCalendar = calendarRepository.getCalendarByCalendarUUID(calendarUUID);
        log.info("inside calendar service impl getCalendar () after db call  ",optionalCalendar);
		if (optionalCalendar.isEmpty()) {
            log.info("optionalCalendar is empty");
			throw new NoSuchElementException(String.format("No such calendar in system %s", calendarUUID ));
		}
        log.info("got the optionalCalendar ");
		return optionalCalendar.get();
	}

	public Calendar getDoctorCalendar(UUID doctorUUID, UUID calendarUUID) {
        log.info("inside calendar service impl getDoctorCalendar () before db call doctorUUID calendarUUID ",doctorUUID,calendarUUID);
		var doctor = doctorServiceImpl.getByUUID(doctorUUID);
        log.info("got the doctor",doctor );
		var optionalCalendar = doctor.getCalendars().stream().filter(c -> c.getCalendarUUID().equals(calendarUUID)).findFirst();

		if (optionalCalendar.isEmpty()) {
            log.info("optionalCalendar is empty");
			throw new NoSuchElementException(String.format("Doctor doesn't have such calendar %s", calendarUUID ));
		}
        log.info("got the calendar",optionalCalendar.get() );
		return optionalCalendar.get();
	}

	public CalendarResponseDTO saveMedicalUniteIntoDoctorCalendar(UUID doctorUUID, CalendarDTO calendarDTO) {
        log.info("inside calendar service impl saveMedicalUniteIntoDoctorCalendar() before db call doctorUUID calendarDTO ",doctorUUID,calendarDTO);
		var doctor = doctorServiceImpl.getByUUID(doctorUUID);
        log.info("got the doctor",doctor );
		var calendar = modelMapper.map(calendarDTO, Calendar.class);
		calendar.setCalendarUUID(UUID.randomUUID());
		calendar.setDoctor(doctor);
		calendarRepository.save(calendar);
        log.info("saveMedicalUniteIntoDoctorCalendar" ,calendar);
		return modelMapper.map(calendar, CalendarResponseDTO.class);
	}

	public CalendarResponseDTO saveMedicalUniteIntoDoctorCalendar(UUID doctorUUID, UUID calendarUUID, UUID medicalUniteUUID) {
        log.info("inside calendar service impl saveMedicalUniteIntoDoctorCalendar() before db call doctorUUID calendarUUID, medicalUniteUUID ",doctorUUID,calendarUUID,medicalUniteUUID);
		doctorServiceImpl.getByUUID(doctorUUID);
        log.info("inside calendar service impl saveMedicalUniteIntoDoctorCalendar() got the doctor ",doctorServiceImpl.getByUUID(doctorUUID));
		doctorMedicalUnitClientImpl.getMedicalUnitResponseDTO(medicalUniteUUID);
        log.info("inside calendar service impl saveMedicalUniteIntoDoctorCalendar() got the getMedicalUnitResponseDTO ",doctorMedicalUnitClientImpl.getMedicalUnitResponseDTO(medicalUniteUUID));
		var calendar = getCalendar(calendarUUID);
        log.info("inside calendar service impl saveMedicalUniteIntoDoctorCalendar() got calender ",calendar);
		if (calendar.getMedicalUnitUUID() != null) {
            log.info("calender is already associated with medicalUnitUUID");
			throw new NoSuchElementException("Calendar already assigned to medicalUnite");
		}
		calendar.setMedicalUnitUUID(medicalUniteUUID);
		calendarRepository.save(calendar);
        log.info("saveMedicalUniteIntoDoctorCalendar" ,calendar);
		return modelMapper.map(calendar, CalendarResponseDTO.class);
	}

	public void editCalendar(UUID doctorUUID, UUID calendarUUID, CalendarDTO calendarDTO) {
        log.info("Inside editCalendar method of CalendarServiceImpl before db call ",doctorUUID,calendarUUID,calendarDTO);
		var calendar = getDoctorCalendar(doctorUUID, calendarUUID);
        log.info("Inside editCalendar method of CalendarServiceImpl got doctor calendar",calendar);
		modelMapper.map(calendarDTO, calendar);
		calendarRepository.save(calendar);
        log.info("Calendar edited successfully");
	}

	public void editCalendarMedicalUnite(UUID doctorUUID, UUID calendarUUID, UUID medicalUniteUUID) {
        log.info("inside calendar service impl editCalendarMedicalUnite() before db call doctorUUID, calendarUUID, medicalUniteUUID ",doctorUUID,calendarUUID,medicalUniteUUID);
		var calendar = getDoctorCalendar(doctorUUID, calendarUUID);
		if (calendar.getMedicalUnitUUID().equals(medicalUniteUUID)) {
            log.info("calender is already associated with medicalUnitUUID");
			throw new NoSuchElementException("Calendar is assigned to this medicalUnite");
		}
		calendar.setMedicalUnitUUID(medicalUniteUUID);
		doctorMedicalUnitClientImpl.getMedicalUnitResponseDTO(medicalUniteUUID);
		calendarRepository.save(calendar);
        log.info("Calendar edited successfully");
	}

	public void deleteDoctorCalendar(UUID doctorUUID, UUID calendarUUID) {
        log.info("inside calendar service impl deleteDoctorCalendar() before db call doctorUUID, calendarUUID ",doctorUUID,calendarUUID);
		var calendar = getDoctorCalendar(doctorUUID, calendarUUID);
		calendarRepository.delete(calendar);
        log.info("Calendar deleted successfully");
	}

	public void removeMedicalUniteFromCalendar(UUID doctorUUID, UUID calendarUUID, UUID medicalUniteUUID) {
        log.info("inside calendar service impl removeMedicalUniteFromCalendar() before db call doctorUUID calendarUUID medicalUniteUUID", doctorUUID,calendarUUID, medicalUniteUUID);
		var calendar = getDoctorCalendar(doctorUUID, calendarUUID);
		if (calendar.getMedicalUnitUUID() == null || !calendar.getMedicalUnitUUID().equals(medicalUniteUUID)) {
            log.info("calendar is isn't assigned to this medicalUnite" );
			throw new NoSuchElementException("Calendar isn't assigned to this medicalUnite");
		}
		calendar.setMedicalUnitUUID(null);
		calendarRepository.save(calendar);
	}

	private Converter<Calendar, CalendarResponseDTO> getCalendarConverter() {
		Converter<Calendar, CalendarResponseDTO> converter = new Converter<>() {
			@Override
			public CalendarResponseDTO convert(MappingContext<Calendar, CalendarResponseDTO> context) {
				Collection<Appointment> appointments = context.getSource().getAppointments();
				if(appointments == null) return context.getDestination();
				context
						.getDestination()
						.setAppointmentsUUID(appointments
								.stream()
								.map(Appointment::getAppointmentUUID)
								.collect(Collectors.toList()));
				return context.getDestination();
			}
		};
		return converter;
	}
}