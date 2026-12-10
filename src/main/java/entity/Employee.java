package entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import javax.persistence.*;

@Entity
@Table(name = "employee")
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	@Column(name = "firstname", nullable = false, length = 50)
	private String firstname;
	@Column(name = "lastname", nullable = false, length = 50)
	private String lastname;
	@Column(name = "email", nullable = false, unique = true, length = 100)
	private String email;
	@Column(name = "phone", nullable = false, unique = true, length = 20)
	private String phone;
	@Column(name = "hiredate")
	private LocalDate hiredate;
	@Column(name = "salary", precision = 10, scale = 2)
	private BigDecimal salary;
	@Column(name = "status", nullable = false, length = 20)
	private String status = "ACTIVE";
	/** soft delete flag: rows are never physically removed */
	@Column(name = "deleted", nullable = false)
	private boolean deleted = false;

	@OneToOne(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	@JoinColumn(name = "address_id")
	private Address address;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "department_id")
	private Department department;

	public String getFullName() {
		return firstname + " " + lastname;
	}

	public int getId() { return id; }
	public void setId(int id) { this.id = id; }
	public String getFirstname() { return firstname; }
	public void setFirstname(String firstname) { this.firstname = firstname; }
	public String getLastname() { return lastname; }
	public void setLastname(String lastname) { this.lastname = lastname; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public LocalDate getHiredate() { return hiredate; }
	public void setHiredate(LocalDate hiredate) { this.hiredate = hiredate; }
	public BigDecimal getSalary() { return salary; }
	public void setSalary(BigDecimal salary) { this.salary = salary; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public boolean isDeleted() { return deleted; }
	public void setDeleted(boolean deleted) { this.deleted = deleted; }
	public Address getAddress() { return address; }
	public void setAddress(Address address) { this.address = address; }
	public Department getDepartment() { return department; }
	public void setDepartment(Department department) { this.department = department; }
}
