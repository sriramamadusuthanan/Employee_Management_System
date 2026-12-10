package entity;

import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Table(name = "leave_request")
public class LeaveRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;
	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;
	@Column(name = "reason", nullable = false, length = 500)
	private String reason;
	/** PENDING, APPROVED, REJECTED */
	@Column(name = "status", nullable = false, length = 20)
	private String status = "PENDING";
	@Column(name = "applied_on")
	private LocalDate appliedOn;
	@Column(name = "reviewed_by", length = 100)
	private String reviewedBy;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "employee_id", nullable = false)
	private Employee employee;

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public LocalDate getStartDate() { return startDate; }
	public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
	public LocalDate getEndDate() { return endDate; }
	public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
	public String getReason() { return reason; }
	public void setReason(String reason) { this.reason = reason; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public LocalDate getAppliedOn() { return appliedOn; }
	public void setAppliedOn(LocalDate appliedOn) { this.appliedOn = appliedOn; }
	public String getReviewedBy() { return reviewedBy; }
	public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }
	public Employee getEmployee() { return employee; }
	public void setEmployee(Employee employee) { this.employee = employee; }
}
