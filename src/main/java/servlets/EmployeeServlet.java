package servlets;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import entity.Employee;
import service.DepartmentService;
import service.EmployeeService;
import util.SessionUser;
import util.ValidationException;
import util.Web;

/**
 * GET  /employees            list (search + pagination)
 * GET  /employees/new        add form
 * GET  /employees/edit?id=   edit form
 * GET  /employees/view?id=   details
 * POST /employees/save       create or update
 * POST /employees/delete     soft delete
 */
@WebServlet("/employees/*")
public class EmployeeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final int PAGE_SIZE = 10;
	private static final String[] FIELDS = { "firstname", "lastname", "email", "phone", "hiredate", "salary",
			"status", "departmentId", "street", "city", "state", "country", "zip" };

	private final EmployeeService service = new EmployeeService();
	private final DepartmentService departments = new DepartmentService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		switch (Web.path(req)) {
		case "":
			list(req, resp);
			break;
		case "/new":
			Map<String, String> form = new HashMap<>();
			form.put("status", "ACTIVE");
			form.put("hiredate", LocalDate.now().toString());
			showForm(req, resp, form, 0);
			break;
		case "/edit":
			int id = Web.intParam(req, "id", 0);
			Employee e = service.findById(id);
			if (e == null) {
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
			showForm(req, resp, service.toForm(e), id);
			break;
		case "/view":
			Employee emp = service.findById(Web.intParam(req, "id", 0));
			if (emp == null) {
				resp.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
			req.setAttribute("employee", emp);
			Web.forward(req, resp, "employee/view.jsp", "Employee Details", "employees");
			break;
		default:
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		switch (Web.path(req)) {
		case "/save":
			save(req, resp);
			break;
		case "/delete":
			delete(req, resp);
			break;
		default:
			resp.sendError(HttpServletResponse.SC_NOT_FOUND);
		}
	}

	private void list(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String q = Web.param(req, "q");
		int dept = Web.intParam(req, "dept", 0);
		Integer deptId = dept > 0 ? dept : null;
		int page = Math.max(1, Web.intParam(req, "page", 1));

		long total = service.count(q, deptId);
		int totalPages = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
		if (page > totalPages) {
			page = totalPages;
		}

		req.setAttribute("employees", service.search(q, deptId, page, PAGE_SIZE));
		req.setAttribute("departments", departments.findAll());
		req.setAttribute("q", q);
		req.setAttribute("dept", deptId == null ? "" : String.valueOf(deptId));
		req.setAttribute("page", page);
		req.setAttribute("totalPages", totalPages);
		req.setAttribute("total", total);
		Web.forward(req, resp, "employee/list.jsp", "Employees", "employees");
	}

	private void showForm(HttpServletRequest req, HttpServletResponse resp, Map<String, String> form, int id)
			throws ServletException, IOException {
		req.setAttribute("form", form);
		req.setAttribute("employeeId", id);
		req.setAttribute("departments", departments.findAll());
		Web.forward(req, resp, "employee/form.jsp", id == 0 ? "Add Employee" : "Edit Employee", "employees");
	}

	private void save(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		SessionUser user = Web.user(req);
		int id = Web.intParam(req, "id", 0);

		Map<String, String> form = new HashMap<>();
		for (String field : FIELDS) {
			form.put(field, Web.param(req, field));
		}
		String password = req.getParameter("loginPassword"); // not trimmed
		form.put("loginPassword", password == null ? "" : password);

		// only an admin may hand out the ADMIN or HR role; everybody else creates plain EMPLOYEE logins
		String accessRole = "EMPLOYEE";
		String requested = Web.param(req, "accessRole");
		if (user.isAdmin() && (requested.equals("ADMIN") || requested.equals("HR"))) {
			accessRole = requested;
		}

		try {
			if (id == 0) {
				service.create(form, accessRole);
				Web.flash(req, "success", "Employee added.");
			} else {
				service.update(id, form);
				Web.flash(req, "success", "Employee updated.");
			}
			Web.redirect(req, resp, "/employees");
		} catch (ValidationException ex) {
			form.remove("loginPassword");
			form.put("accessRole", requested);
			req.setAttribute("errors", ex.getErrors());
			showForm(req, resp, form, id);
		}
	}

	private void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
		SessionUser user = Web.user(req);
		int id = Web.intParam(req, "id", 0);
		if (user.getEmployeeId() != null && user.getEmployeeId() == id) {
			Web.flash(req, "error", "You cannot delete your own employee record.");
		} else {
			service.delete(id);
			Web.flash(req, "success", "Employee deleted.");
		}
		Web.redirect(req, resp, "/employees");
	}
}
