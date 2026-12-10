package filter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import util.SessionUser;
import util.Web;

/**
 * One filter for every request: UTF-8, security headers, login check,
 * role check and CSRF token check on POST.
 */
@WebFilter("/*")
public class SecurityFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse resp = (HttpServletResponse) response;

		req.setCharacterEncoding("UTF-8");
		resp.setHeader("X-Content-Type-Options", "nosniff");
		resp.setHeader("X-Frame-Options", "DENY");
		resp.setHeader("Referrer-Policy", "same-origin");

		String path = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());

		if (path.startsWith("/css/") || path.equals("/login")) {
			chain.doFilter(request, response);
			return;
		}

		SessionUser user = Web.user(req);
		if (user == null) {
			Web.redirect(req, resp, "/login");
			return;
		}

		// stop the browser from showing private pages again after logout (Back button)
		resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
		resp.setHeader("Pragma", "no-cache");
		resp.setDateHeader("Expires", 0);

		String method = req.getMethod();
		if (!allowed(path, method, user)) {
			resp.sendError(HttpServletResponse.SC_FORBIDDEN);
			return;
		}

		if ("POST".equalsIgnoreCase(method)) {
			String expected = (String) req.getSession().getAttribute("csrf");
			String sent = req.getParameter("csrf");
			if (expected == null || sent == null || !MessageDigest.isEqual(
					expected.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
				resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token");
				return;
			}
		}

		chain.doFilter(request, response);
	}

	private boolean allowed(String path, String method, SessionUser user) {
		boolean manager = user.isManager();
		if (path.startsWith("/employees")) {
			return manager;
		}
		if (path.startsWith("/departments")) {
			return "GET".equalsIgnoreCase(method) ? manager : user.isAdmin();
		}
		if (path.startsWith("/attendance/all")) {
			return manager;
		}
		if (path.startsWith("/leaves/manage") || path.equals("/leaves/decide")) {
			return manager;
		}
		return true; // dashboard, profile, logout, own attendance and leaves
	}
}
