package servlets;

import java.io.IOException;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.AttendanceService;
import service.DashboardService;
import util.SessionUser;
import util.Web;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final DashboardService dashboard = new DashboardService();
	private final AttendanceService attendance = new AttendanceService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		if (user.isManager()) {
			req.setAttribute("totalEmployees", dashboard.totalEmployees());
			req.setAttribute("totalDepartments", dashboard.totalDepartments());
			req.setAttribute("pendingLeaves", dashboard.pendingLeaves());
			req.setAttribute("presentToday", dashboard.presentToday());
			req.setAttribute("byDepartment", dashboard.employeesByDepartment());
		}
		if (user.isLinkedToEmployee()) {
			req.setAttribute("todayAttendance", attendance.today(user.getEmployeeId()));
		}
		req.setAttribute("today", LocalDate.now());
		Web.forward(req, resp, "dashboard.jsp", "Dashboard", "dashboard");
	}
}
