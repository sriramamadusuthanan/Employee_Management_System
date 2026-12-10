package service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import DAO_layer.LeaveRequestDao;
import entity.LeaveRequest;
import util.SessionUser;
import util.ValidationException;

public class LeaveService {

	private final LeaveRequestDao dao = new LeaveRequestDao();

	public void apply(int employeeId, String startText, String endText, String reason) {
		List<String> errors = new ArrayList<>();
		LocalDate start = parse(startText, "Start date", errors);
		LocalDate end = parse(endText, "End date", errors);
		if (start != null && end != null) {
			if (end.isBefore(start)) {
				errors.add("End date cannot be before the start date.");
			} else if (start.isBefore(LocalDate.now())) {
				errors.add("Start date cannot be in the past.");
			} else if (ChronoUnit.DAYS.between(start, end) > 90) {
				errors.add("A single leave request cannot be longer than 90 days.");
			} else if (dao.hasOverlap(employeeId, start, end)) {
				errors.add("You already have a leave request that overlaps these dates.");
			}
		}
		if (reason.isEmpty() || reason.length() > 500) {
			errors.add("Reason is required (max 500 characters).");
		}
		if (!errors.isEmpty()) {
			throw new ValidationException(errors);
		}
		dao.create(employeeId, start, end, reason);
	}

	/** decision is "APPROVE" or "REJECT" */
	public void decide(int leaveId, String decision, SessionUser reviewer) {
		String status;
		if ("APPROVE".equals(decision)) {
			status = "APPROVED";
		} else if ("REJECT".equals(decision)) {
			status = "REJECTED";
		} else {
			throw new ValidationException("Unknown decision.");
		}
		LeaveRequest l = dao.findById(leaveId);
		if (l == null) {
			throw new ValidationException("Leave request not found.");
		}
		if (!"PENDING".equals(l.getStatus())) {
			throw new ValidationException("This request has already been processed.");
		}
		if (reviewer.getEmployeeId() != null && reviewer.getEmployeeId() == l.getEmployee().getId()) {
			throw new ValidationException("You cannot approve or reject your own leave request.");
		}
		dao.decide(leaveId, status, reviewer.getUsername());
	}

	public List<LeaveRequest> forEmployee(int employeeId) {
		return dao.findByEmployee(employeeId);
	}

	public List<LeaveRequest> byStatus(String status) {
		return dao.findByStatus(status);
	}

	private LocalDate parse(String text, String label, List<String> errors) {
		if (text.isEmpty()) {
			errors.add(label + " is required.");
			return null;
		}
		try {
			return LocalDate.parse(text);
		} catch (DateTimeParseException ex) {
			errors.add(label + " is not a valid date.");
			return null;
		}
	}
}
