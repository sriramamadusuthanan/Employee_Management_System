package servlets;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.AttendanceService;
import util.SessionUser;
import util.ValidationException;
import util.Web;

/**
 * GET  /attendance          my attendance (check in / out)
 * GET  /attendance/all      HR/admin: everybody's attendance for a day
 * POST /attendance/checkin, /attendance/checkout
 */
@WebServlet("/attendance/*")
public class AttendanceServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final AttendanceService service = new AttendanceService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		switch (Web.path(req)) {
		case "":
			if (!user.isLinkedToEmployee()) {
				Web.redirect(req, resp, user.isManager() ? "/attendance/all" : "/dashboard");
				return;
			}
			req.setAttribute("todayRecord", service.today(user.getEmployeeId()));
			req.setAttribute("history", service.history(user.getEmployeeId()));
			Web.forward(req, resp, "attendance/my.jsp", "My Attendance", "attendance");
			break;
		case "/all":
			LocalDate date = LocalDate.now();
			String text = Web.param(req, "date");
			if (!text.isEmpty()) {
				try {
					date = LocalDate.parse(text);
				} catch (DateTimeParseException ignored) {
					// keep today
				}
			}
			req.setAttribute("date", date);
			req.setAttribute("records", service.forDate(date));
			Web.forward(req, resp, "attendance/all.jsp", "Attendance Log", "attendanceAll");
			break;
		default:
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		if (!user.isLinkedToEmployee()) {
			Web.flash(req, "error", "Your login is not linked to an employee record.");
			Web.redirect(req, resp, "/dashboard");
			return;
		}
		try {
			switch (Web.path(req)) {
			case "/checkin":
				service.checkIn(user.getEmployeeId());
				Web.flash(req, "success", "Checked in. Have a good day!");
				break;
			case "/checkout":
				service.checkOut(user.getEmployeeId());
				Web.flash(req, "success", "Checked out. See you tomorrow!");
				break;
			default:
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
		} catch (ValidationException ex) {
			Web.flash(req, "error", ex.getMessage());
		}
		Web.redirect(req, resp, "/attendance");
	}
}
