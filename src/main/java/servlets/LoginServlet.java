package servlets;

import java.io.IOException;
import java.security.SecureRandom;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import service.AuthService;
import util.LoginThrottle;
import util.SessionUser;
import util.ValidationException;
import util.Web;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final SecureRandom RANDOM = new SecureRandom();

	private final AuthService auth = new AuthService();

	@Override
	protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		if (Web.user(req) != null) {
			Web.redirect(req, resp, "/dashboard");
			return;
		}
		req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		String username = Web.param(req, "username");
		String password = req.getParameter("password");
		if (password == null) {
			password = "";
		}
		String key = username.toLowerCase();

		if (LoginThrottle.isBlocked(key)) {
			fail(req, resp, username, "Too many failed attempts. Please try again in 10 minutes.");
			return;
		}

		SessionUser user;
		try {
			user = auth.login(username, password);
		} catch (ValidationException ex) {
			fail(req, resp, username, ex.getMessage());
			return;
		}
		if (user == null) {
			LoginThrottle.failure(key);
			fail(req, resp, username, "Invalid username or password.");
			return;
		}

		LoginThrottle.success(key);
		HttpSession old = req.getSession(false);
		if (old != null) {
			old.invalidate(); // new session id after login (prevents session fixation)
		}
		HttpSession session = req.getSession(true);
		session.setAttribute("user", user);
		session.setAttribute("csrf", newToken());
		Web.redirect(req, resp, "/dashboard");
	}

	private void fail(HttpServletRequest req, HttpServletResponse resp, String username, String message)
			throws ServletException, IOException {
		req.setAttribute("error", message);
		req.setAttribute("username", username);
		req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
	}

	private String newToken() {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes) {
			sb.append(String.format("%02x", b));
		}
		return sb.toString();
	}
}
