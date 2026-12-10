package entity;

import java.time.LocalDate;
import java.time.LocalTime;

import javax.persistence.*;

@Entity
@Table(name = "attendance", uniqueConstraints = @UniqueConstraint(columnNames = { "employee_id", "work_date" }))
public class Attendance {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "work_date", nullable = false)
	private LocalDate workDate;
	@Column(name = "check_in")
	private LocalTime checkIn;
	@Column(name = "check_out")
	private LocalTime checkOut;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "employee_id", nullable = false)
	private Employee employee;

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public LocalDate getWorkDate() { return workDate; }
	public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
	public LocalTime getCheckIn() { return checkIn; }
	public void setCheckIn(LocalTime checkIn) { this.checkIn = checkIn; }
	public LocalTime getCheckOut() { return checkOut; }
	public void setCheckOut(LocalTime checkOut) { this.checkOut = checkOut; }
	public Employee getEmployee() { return employee; }
	public void setEmployee(Employee employee) { this.employee = employee; }
}
