package DAO_layer;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import entity.Attendance;
import entity.Employee;

public class AttendanceDao extends BaseDao {

	public Attendance findByEmployeeAndDate(int employeeId, LocalDate date) {
		return read(s -> s.createQuery(
				"from Attendance a where a.employee.id = :e and a.workDate = :d", Attendance.class)
				.setParameter("e", employeeId).setParameter("d", date).uniqueResult());
	}

	public void checkIn(int employeeId, LocalDate date, LocalTime time) {
		run(s -> {
			Attendance a = new Attendance();
			a.setEmployee(s.getReference(Employee.class, employeeId));
			a.setWorkDate(date);
			a.setCheckIn(time);
			s.persist(a);
		});
	}

	public void checkOut(int attendanceId, LocalTime time) {
		run(s -> {
			Attendance a = s.get(Attendance.class, attendanceId);
			if (a != null && a.getCheckOut() == null) {
				a.setCheckOut(time);
			}
		});
	}

	public List<Attendance> findByEmployee(int employeeId, int max) {
		return read(s -> s.createQuery(
				"from Attendance a where a.employee.id = :e order by a.workDate desc", Attendance.class)
				.setParameter("e", employeeId).setMaxResults(max).list());
	}

	public List<Attendance> findByDate(LocalDate date) {
		return read(s -> s.createQuery(
				"select a from Attendance a join fetch a.employee e where a.workDate = :d order by e.firstname",
				Attendance.class).setParameter("d", date).list());
	}

	public long countByDate(LocalDate date) {
		return read(s -> s.createQuery("select count(a) from Attendance a where a.workDate = :d", Long.class)
				.setParameter("d", date).uniqueResult());
	}
}
