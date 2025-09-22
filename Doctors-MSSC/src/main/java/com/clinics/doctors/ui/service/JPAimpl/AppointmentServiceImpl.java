package com.clinics.doctors.ui.service.JPAimpl;

import com.clinics.common.DTO.request.outer.doctor.AppointmentDTO;
import com.clinics.common.DTO.response.outer.AppointmentResponseDTO;
import com.clinics.common.exception.validators.AppointmentAlreadyBookedException;
import com.clinics.doctors.data.model.Appointment;
import com.clinics.doctors.data.repositorie.RepositoryAppointment;
import com.clinics.doctors.ui.service.AppointmentService;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;
@Slf4j
@Transactional
@Service
public class AppointmentServiceImpl implements AppointmentService {

	final private RepositoryAppointment appointmentRepository;
	final private CalendarServiceImpl calendarServiceImpl;
	final private ModelMapper modelMapper;

	public AppointmentServiceImpl(
			RepositoryAppointment appointmentRepository,
			CalendarServiceImpl calendarServiceImpl,
			ModelMapper modelMapper) {
		this.appointmentRepository = appointmentRepository;
		this.calendarServiceImpl = calendarServiceImpl;
		this.modelMapper = modelMapper;
        log.info("inside AppointmentServiceImpl constructor");
	}

	public List<AppointmentResponseDTO> getAllDoctorAppointments(UUID doctorUUID, UUID calendarUUID) {
        log.info("inside AppointmentServiceImpl getAllDoctorAppointments() before db call doctorUUID ,calendarUUID",doctorUUID,calendarUUID);
		var calendar = calendarServiceImpl.getDoctorCalendar(doctorUUID, calendarUUID);
        log.info("inside AppointmentServiceImpl getAllDoctorAppointments() doctorUUID calendarUUID",doctorUUID,calendarUUID);
		return calendar
				.getAppointments()
				.stream()
				.map(appointment -> modelMapper.map(appointment, AppointmentResponseDTO.class))
				.collect(Collectors.toList());

	}

	public AppointmentResponseDTO getDoctorAppointment(UUID doctorUUID, UUID calendarUUID, UUID appointmentUUID) {
        log.info("inside AppointmentServiceImpl getDoctorAppointment() before db call doctorUUID calendarUUID appointmentUUID",doctorUUID,calendarUUID,appointmentUUID);
		var optionalAppointmentResponseDTO = getAllDoctorAppointments(doctorUUID, calendarUUID)
				.stream()
				.filter(appointmentResponseDTO -> appointmentResponseDTO.getAppointmentUUID().equals(appointmentUUID))
				.findFirst();
        log.info("inside AppointmentServiceImpl getDoctorAppointment() doctorUUID calendarUUID",doctorUUID,calendarUUID);
		if (optionalAppointmentResponseDTO.isEmpty()) {
            log.info("optionalAppointmentResponseDTO is empty ");
			throw new NoSuchElementException(String.format("Calendar doesn't have such appointment %s", appointmentUUID ));
		}
		return optionalAppointmentResponseDTO.get();
	}

	public AppointmentResponseDTO saveAppointment(UUID doctorUUID, UUID calendarUUID, AppointmentDTO appointmentDTO) {
        log.info("Inside AppointmentServiceImpl saveAppointment() doctorUUID calendarUUID appointmentDTO",doctorUUID,calendarUUID,appointmentDTO);
		var calendar = calendarServiceImpl.getDoctorCalendar(doctorUUID, calendarUUID);
        log.info("Inside AppointmentServiceImpl saveAppointment() after db call doctorUUID calendarUUID ",doctorUUID,calendarUUID);
		//todo some meat left
		if (calendar
				.getAppointments()
				.stream()
				.anyMatch(appointment -> appointment.getLocalDateTime()
						.equals(appointmentDTO.getLocalDateTime()))) {
            log.info("AppointmentDTO is already booked ");
			throw new NoSuchElementException("Calendar already have appointment on this time");
		}
		var appointment = modelMapper.map(appointmentDTO, Appointment.class);
		appointment.setAppointmentUUID(UUID.randomUUID());
		appointment.setCalendar(calendar);
		appointment = appointmentRepository.save(appointment);
        log.info("inside AppointmentServiceImpl saveAppointment() after db call appointment booked ",appointment);
		return modelMapper.map(appointment, AppointmentResponseDTO.class);
	}

	public List<AppointmentResponseDTO> saveAppointments(UUID doctorUUID, UUID calendarUUID, List<AppointmentDTO> listDddEditAppointmentDTO) {
        log.info("inside AppointmentServiceImpl saveAppointments() doctorUUID calendarUUID, listDddEditAppointmentDTO",doctorUUID,calendarUUID,listDddEditAppointmentDTO);
		return listDddEditAppointmentDTO
				.stream()
				.map(appointmentDTO -> saveAppointment(doctorUUID, calendarUUID, appointmentDTO))
				.collect(Collectors.toList());
	}

	public void editAppointment(UUID doctorUUID, UUID calendarUUID, UUID appointmentUUID, AppointmentDTO appointmentDTO) {
        log.info("inside AppointmentServiceImpl editAppointment()before db call doctorUUID calendarUUID appointmentUUID appointmentDTO",doctorUUID,calendarUUID,appointmentUUID,appointmentDTO);
		var calendar = calendarServiceImpl.getDoctorCalendar(doctorUUID, calendarUUID);
		var optionalAppointment = calendar.getAppointments().stream().filter(a -> a.getAppointmentUUID().equals(appointmentUUID)).findFirst();
        log.info("inside AppointmentServiceImpl editAppointment()after db call ");
		if (optionalAppointment.isEmpty()) {
            log.info("AppointmentDTO is empty");
			throw new NoSuchElementException("Calendar doesn't have such appointment");
		}
		var appointment = optionalAppointment.get();
		if(appointment.getPatientUUID()!=null){
            log.info("appointment.getPatientUUID()",appointment.getPatientUUID());
			throw new AppointmentAlreadyBookedException(appointmentUUID);
		}
		modelMapper.map(appointmentDTO, appointment);
		appointmentRepository.save(appointment);
        log.info("inside AppointmentServiceImpl editAppointment() after db call appointment booked ",appointment);
	}

	public void deleteAppointment(UUID doctorUUID, UUID calendarUUID, UUID appointmentUUID) {
        log.info("inside AppointmentServiceImpl deleteAppointment() before db call doctorUUID calendarUUID appointmentUUID ",doctorUUID,calendarUUID,appointmentUUID);
		var calendar = calendarServiceImpl.getDoctorCalendar(doctorUUID, calendarUUID);
        log.info("inside AppointmentServiceImpl deleteAppointment() after db call calendar ",calendar);
		var appointment = calendar.getAppointments().stream().filter(a -> a.getAppointmentUUID().equals(appointmentUUID)).findFirst();
		if (appointment.isEmpty()) {
            log.info("appointment is empty");
			throw new NoSuchElementException("Calendar doesn't have such appointment");
		}
		appointmentRepository.delete(appointment.get());
        log.info("appointment deleted successfully");
	}
}
