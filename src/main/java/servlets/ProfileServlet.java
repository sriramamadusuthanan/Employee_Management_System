package servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.AuthService;
import service.EmployeeService;
import util.SessionUser;
import util.ValidationException;
import util.Web;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final AuthService auth = new AuthService();
	private final EmployeeService employees = new EmployeeService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		if (user.isLinkedToEmployee()) {
			req.setAttribute("employee", employees.findById(user.getEmployeeId()));
		}
		Web.forward(req, resp, "profile.jsp", "My Profile", "profile");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		String oldPw = nz(req.getParameter("oldPassword"));
		String newPw = nz(req.getParameter("newPassword"));
		String confirm = nz(req.getParameter("confirmPassword"));
		try {
			auth.changePassword(user.getUserId(), oldPw, newPw, confirm);
			Web.flash(req, "success", "Password changed.");
		} catch (ValidationException ex) {
			Web.flash(req, "error", ex.getMessage());
		}
		Web.redirect(req, resp, "/profile");
	}

	private static String nz(String s) {
		return s == null ? "" : s;
	}
}
