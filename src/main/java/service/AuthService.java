package service;

import java.util.HashSet;
import java.util.Set;

import DAO_layer.UserDao;
import entity.Employee;
import entity.Role;
import entity.User;
import util.PasswordUtil;
import util.SessionUser;
import util.ValidationException;

public class AuthService {

	private final UserDao userDao = new UserDao();

	/** returns the session user, or null when username/password are wrong */
	public SessionUser login(String username, String password) {
		if (username.isEmpty() || password.isEmpty()) {
			return null;
		}
		User u = userDao.findByUsername(username);
		if (u == null || !PasswordUtil.matches(password, u.getPassword())) {
			return null;
		}
		Employee e = u.getEmployee();
		if (e != null && (e.isDeleted() || !"ACTIVE".equals(e.getStatus()))) {
			throw new ValidationException("This account has been disabled. Please contact HR.");
		}
		Set<String> roles = new HashSet<>();
		for (Role r : u.getRoles()) {
			roles.add(r.getName());
		}
		String display = e != null ? e.getFullName() : u.getUsername();
		return new SessionUser(u.getId(), u.getUsername(), display, e != null ? e.getId() : null, roles);
	}

	public void changePassword(int userId, String oldPassword, String newPassword, String confirm) {
		User u = userDao.findById(userId);
		if (u == null || !PasswordUtil.matches(oldPassword, u.getPassword())) {
			throw new ValidationException("Current password is incorrect.");
		}
		if (newPassword.length() < 8) {
			throw new ValidationException("New password must be at least 8 characters.");
		}
		if (!newPassword.equals(confirm)) {
			throw new ValidationException("New password and confirmation do not match.");
		}
		userDao.updatePassword(userId, PasswordUtil.hash(newPassword));
	}
}
