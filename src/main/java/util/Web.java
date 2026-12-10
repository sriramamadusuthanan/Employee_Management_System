package util;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Small helpers shared by the servlets. */
public final class Web {
	private Web() {
	}

	public static String param(HttpServletRequest req, String name) {
		String v = req.getParameter(name);
		return v == null ? "" : v.trim();
	}

	public static int intParam(HttpServletRequest req, String name, int fallback) {
		try {
			return Integer.parseInt(param(req, name));
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	/** "" for /employees, "/new" for /employees/new */
	public static String path(HttpServletRequest req) {
		String p = req.getPathInfo();
		return (p == null || p.equals("/")) ? "" : p;
	}

	public static SessionUser user(HttpServletRequest req) {
		HttpSession s = req.getSession(false);
		return s == null ? null : (SessionUser) s.getAttribute("user");
	}

	/** type: "success" or "error"; shown once on the next page */
	public static void flash(HttpServletRequest req, String type, String message) {
		HttpSession s = req.getSession();
		s.setAttribute("flash", message);
		s.setAttribute("flashType", type);
	}

	public static void forward(HttpServletRequest req, HttpServletResponse resp, String view, String title, String nav)
			throws ServletException, IOException {
		req.setAttribute("pageTitle", title);
		req.setAttribute("activeNav", nav);
		req.getRequestDispatcher("/WEB-INF/views/" + view).forward(req, resp);
	}

	public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
		resp.sendRedirect(req.getContextPath() + path);
	}
}
