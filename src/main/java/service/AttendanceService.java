package service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import javax.persistence.PersistenceException;

import DAO_layer.AttendanceDao;
import entity.Attendance;
import util.ValidationException;

public class AttendanceService {

	private final AttendanceDao dao = new AttendanceDao();

	public void checkIn(int employeeId) {
		LocalDate today = LocalDate.now();
		if (dao.findByEmployeeAndDate(employeeId, today) != null) {
			throw new ValidationException("You have already checked in today.");
		}
		try {
			dao.checkIn(employeeId, today, LocalTime.now().withNano(0));
		} catch (PersistenceException ex) {
			throw new ValidationException("You have already checked in today.");
		}
	}

	public void checkOut(int employeeId) {
		Attendance a = dao.findByEmployeeAndDate(employeeId, LocalDate.now());
		if (a == null) {
			throw new ValidationException("You have not checked in today.");
		}
		if (a.getCheckOut() != null) {
			throw new ValidationException("You have already checked out today.");
		}
		dao.checkOut(a.getId(), LocalTime.now().withNano(0));
	}

	public Attendance today(int employeeId) {
		return dao.findByEmployeeAndDate(employeeId, LocalDate.now());
	}

	public List<Attendance> history(int employeeId) {
		return dao.findByEmployee(employeeId, 31);
	}

	public List<Attendance> forDate(LocalDate date) {
		return dao.findByDate(date);
	}
}
