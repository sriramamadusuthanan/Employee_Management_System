package servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import service.DepartmentService;
import util.SessionUser;
import util.ValidationException;
import util.Web;

/** GET /departments (list + add/edit form), POST /departments/save, POST /departments/delete */
@WebServlet("/departments/*")
public class DepartmentServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final DepartmentService service = new DepartmentService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (!Web.path(req).isEmpty()) {
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}
		int editId = Web.intParam(req, "edit", 0);
		if (editId > 0 && Web.user(req).isAdmin()) {
			req.setAttribute("editing", service.findById(editId));
		}
		req.setAttribute("departments", service.findAll());
		Web.forward(req, resp, "department/list.jsp", "Departments", "departments");
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		if (!user.isAdmin()) {
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		try {
			switch (Web.path(req)) {
			case "/save":
				service.save(Web.intParam(req, "id", 0), Web.param(req, "name"));
				Web.flash(req, "success", "Department saved.");
				break;
			case "/delete":
				service.delete(Web.intParam(req, "id", 0));
				Web.flash(req, "success", "Department deleted.");
				break;
			default:
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
		} catch (ValidationException ex) {
			Web.flash(req, "error", ex.getMessage());
		}
		Web.redirect(req, resp, "/departments");
	}
}
