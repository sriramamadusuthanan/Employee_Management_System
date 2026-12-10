package service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import javax.persistence.PersistenceException;

import DAO_layer.DepartmentDao;
import DAO_layer.EmployeeDao;
import DAO_layer.UserDao;
import entity.Address;
import entity.Department;
import entity.Employee;
import entity.User;
import util.Db;
import util.PasswordUtil;
import util.ValidationException;

/**
 * Business rules for employees. Form data arrives as Map&lt;String,String&gt; with the keys:
 * firstname, lastname, email, phone, hiredate, salary, status, departmentId,
 * street, city, state, country, zip, loginPassword.
 */
public class EmployeeService {

	private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
	private static final Pattern PHONE = Pattern.compile("^\\+?\\d{7,15}$");

	private final EmployeeDao employeeDao = new EmployeeDao();
	private final DepartmentDao departmentDao = new DepartmentDao();
	private final UserDao userDao = new UserDao();

	public List<Employee> search(String q, Integer deptId, int page, int size) {
		return employeeDao.search(q, deptId, page, size);
	}

	public long count(String q, Integer deptId) {
		return employeeDao.count(q, deptId);
	}

	public Employee findById(int id) {
		return employeeDao.findById(id);
	}

	/** accessRole is ADMIN, HR or EMPLOYEE; only used when a login password is given */
	public Employee create(Map<String, String> form, String accessRole) {
		Employee e = new Employee();
		List<String> errors = new ArrayList<>();
		apply(form, e, errors, 0);

		String password = form.getOrDefault("loginPassword", "");
		if (!password.isEmpty() && password.length() < 8) {
			errors.add("Login password must be at least 8 characters.");
		}
		if (!errors.isEmpty()) {
			throw new ValidationException(errors);
		}

		User user = null;
		if (!password.isEmpty()) {
			if (userDao.existsByUsername(e.getEmail())) {
				throw new ValidationException("A login for " + e.getEmail() + " already exists.");
			}
			user = new User();
			user.setUsername(e.getEmail());
			user.setPassword(PasswordUtil.hash(password));
		}
		try {
			employeeDao.saveWithAccount(e, user, accessRole);
		} catch (PersistenceException ex) {
			if (Db.isConstraintViolation(ex)) {
				throw new ValidationException("Email or phone number is already in use.");
			}
			throw ex;
		}
		return e;
	}

	public void update(int id, Map<String, String> form) {
		Employee e = employeeDao.findById(id);
		if (e == null) {
			throw new ValidationException("Employee not found.");
		}
		List<String> errors = new ArrayList<>();
		apply(form, e, errors, id);
		if (!errors.isEmpty()) {
			throw new ValidationException(errors);
		}
		try {
			employeeDao.merge(e);
		} catch (PersistenceException ex) {
			if (Db.isConstraintViolation(ex)) {
				throw new ValidationException("Email or phone number is already in use.");
			}
			throw ex;
		}
	}

	public void delete(int id) {
		employeeDao.softDelete(id);
	}

	public Map<String, String> toForm(Employee e) {
		Map<String, String> f = new HashMap<>();
		f.put("firstname", e.getFirstname());
		f.put("lastname", e.getLastname());
		f.put("email", e.getEmail());
		f.put("phone", e.getPhone());
		f.put("hiredate", e.getHiredate() == null ? "" : e.getHiredate().toString());
		f.put("salary", e.getSalary() == null ? "" : e.getSalary().toPlainString());
		f.put("status", e.getStatus());
		f.put("departmentId", e.getDepartment() == null ? "" : String.valueOf(e.getDepartment().getId()));
		Address a = e.getAddress();
		if (a != null) {
			f.put("street", nz(a.getStreet()));
			f.put("city", nz(a.getCity()));
			f.put("state", nz(a.getState()));
			f.put("country", nz(a.getCountry()));
			f.put("zip", nz(a.getZip()));
		}
		return f;
	}

	/** validates the form and copies the values onto the employee; problems go into errors */
	private void apply(Map<String, String> f, Employee e, List<String> errors, int selfId) {
		String first = get(f, "firstname");
		String last = get(f, "lastname");
		if (first.isEmpty() || first.length() > 50) {
			errors.add("First name is required (max 50 characters).");
		}
		if (last.isEmpty() || last.length() > 50) {
			errors.add("Last name is required (max 50 characters).");
		}

		String email = get(f, "email").toLowerCase();
		if (!EMAIL.matcher(email).matches() || email.length() > 100) {
			errors.add("Enter a valid email address.");
		} else if (employeeDao.existsByEmail(email, selfId)) {
			errors.add("This email is already used by another employee.");
		}

		String phone = get(f, "phone").replaceAll("[\\s-]", "");
		if (!PHONE.matcher(phone).matches()) {
			errors.add("Phone must be 7 to 15 digits (an optional leading + is allowed).");
		} else if (employeeDao.existsByPhone(phone, selfId)) {
			errors.add("This phone number is already used by another employee.");
		}

		LocalDate hire = null;
		String hireText = get(f, "hiredate");
		if (hireText.isEmpty()) {
			errors.add("Hire date is required.");
		} else {
			try {
				hire = LocalDate.parse(hireText);
			} catch (DateTimeParseException ex) {
				errors.add("Hire date is not a valid date.");
			}
		}

		BigDecimal salary = null;
		String salaryText = get(f, "salary");
		if (!salaryText.isEmpty()) {
			try {
				salary = new BigDecimal(salaryText);
				if (salary.signum() < 0 || salary.scale() > 2 || salary.compareTo(new BigDecimal("99999999.99")) > 0) {
					errors.add("Salary must be between 0 and 99,999,999.99 with at most 2 decimals.");
				}
			} catch (NumberFormatException ex) {
				errors.add("Salary must be a number.");
			}
		}

		String status = get(f, "status");
		if (!status.equals("ACTIVE") && !status.equals("INACTIVE")) {
			errors.add("Status must be ACTIVE or INACTIVE.");
		}

		Department dept = null;
		String deptText = get(f, "departmentId");
		if (!deptText.isEmpty() && !deptText.equals("0")) {
			try {
				dept = departmentDao.findById(Integer.parseInt(deptText));
			} catch (NumberFormatException ex) {
				dept = null;
			}
			if (dept == null) {
				errors.add("Selected department does not exist.");
			}
		}

		String street = get(f, "street");
		String city = get(f, "city");
		String state = get(f, "state");
		String country = get(f, "country");
		String zip = get(f, "zip");
		if (street.length() > 150 || city.length() > 80 || state.length() > 80 || country.length() > 80
				|| zip.length() > 15) {
			errors.add("One of the address fields is too long.");
		}

		if (!errors.isEmpty()) {
			return;
		}

		e.setFirstname(first);
		e.setLastname(last);
		e.setEmail(email);
		e.setPhone(phone);
		e.setHiredate(hire);
		e.setSalary(salary);
		e.setStatus(status);
		e.setDepartment(dept);

		boolean noAddress = street.isEmpty() && city.isEmpty() && state.isEmpty() && country.isEmpty()
				&& zip.isEmpty();
		if (noAddress) {
			e.setAddress(null); // orphanRemoval deletes the old address row
		} else {
			Address a = e.getAddress() != null ? e.getAddress() : new Address();
			a.setStreet(street);
			a.setCity(city);
			a.setState(state);
			a.setCountry(country);
			a.setZip(zip);
			e.setAddress(a);
		}
	}

	private static String get(Map<String, String> f, String key) {
		String v = f.get(key);
		return v == null ? "" : v.trim();
	}

	private static String nz(String s) {
		return s == null ? "" : s;
	}
}
