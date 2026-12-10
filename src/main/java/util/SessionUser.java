package util;

import java.io.Serializable;
import java.util.Set;

/** What we keep in the HTTP session. Plain data only, so JSPs never touch lazy Hibernate proxies. */
public class SessionUser implements Serializable {
	private static final long serialVersionUID = 1L;

	private final int userId;
	private final String username;
	private final String displayName;
	private final Integer employeeId;
	private final Set<String> roles;

	public SessionUser(int userId, String username, String displayName, Integer employeeId, Set<String> roles) {
		this.userId = userId;
		this.username = username;
		this.displayName = displayName;
		this.employeeId = employeeId;
		this.roles = roles;
	}

	public int getUserId() { return userId; }
	public String getUsername() { return username; }
	public String getDisplayName() { return displayName; }
	public Integer getEmployeeId() { return employeeId; }
	public Set<String> getRoles() { return roles; }

	public boolean isAdmin() { return roles.contains("ADMIN"); }
	public boolean isHr() { return roles.contains("HR"); }
	public boolean isManager() { return isAdmin() || isHr(); }
	public boolean isLinkedToEmployee() { return employeeId != null; }
}
