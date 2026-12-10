package servlets;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.LeaveService;
import util.SessionUser;
import util.ValidationException;
import util.Web;

/**
 * GET  /leaves            my leave requests + apply form
 * GET  /leaves/manage     HR/admin: all requests (optional ?status=)
 * POST /leaves/apply      apply for leave
 * POST /leaves/decide     HR/admin: approve or reject
 */
@WebServlet("/leaves/*")
public class LeaveServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final List<String> STATUSES = Arrays.asList("PENDING", "APPROVED", "REJECTED");

	private final LeaveService service = new LeaveService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		switch (Web.path(req)) {
		case "":
			if (!user.isLinkedToEmployee()) {
				Web.redirect(req, resp, user.isManager() ? "/leaves/manage" : "/dashboard");
				return;
			}
			req.setAttribute("leaves", service.forEmployee(user.getEmployeeId()));
			Web.forward(req, resp, "leave/my.jsp", "My Leaves", "leaves");
			break;
		case "/manage":
			String status = cleanStatus(Web.param(req, "status"));
			req.setAttribute("status", status);
			req.setAttribute("requests", service.byStatus(status));
			Web.forward(req, resp, "leave/manage.jsp", "Leave Requests", "leavesManage");
			break;
		default:
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		switch (Web.path(req)) {
		case "/apply":
			if (!user.isLinkedToEmployee()) {
				Web.flash(req, "error", "Your login is not linked to an employee record.");
				Web.redirect(req, resp, "/dashboard");
				return;
			}
			try {
				service.apply(user.getEmployeeId(), Web.param(req, "startDate"), Web.param(req, "endDate"),
						Web.param(req, "reason"));
				Web.flash(req, "success", "Leave request submitted.");
			} catch (ValidationException ex) {
				Web.flash(req, "error", String.join(" ", ex.getErrors()));
			}
			Web.redirect(req, resp, "/leaves");
			break;
		case "/decide":
			try {
				service.decide(Web.intParam(req, "id", 0), Web.param(req, "decision"), user);
				Web.flash(req, "success", "Leave request updated.");
			} catch (ValidationException ex) {
				Web.flash(req, "error", ex.getMessage());
			}
			String back = cleanStatus(Web.param(req, "status"));
			Web.redirect(req, resp, "/leaves/manage" + (back.isEmpty() ? "" : "?status=" + back));
			break;
		default:
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	/** only known status values are accepted, so the value is safe to put in a URL */
	private String cleanStatus(String s) {
		return STATUSES.contains(s) ? s : "";
	}
}
