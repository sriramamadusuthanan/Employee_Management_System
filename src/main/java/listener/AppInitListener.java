package listener;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import DAO_layer.DepartmentDao;
import DAO_layer.RoleDao;
import DAO_layer.UserDao;
import congi.HibernateUtil;
import entity.Department;
import entity.Role;
import entity.User;
import util.PasswordUtil;

/** Builds the SessionFactory at startup (creating tables) and seeds the first data. */
@WebListener
public class AppInitListener implements ServletContextListener {

	private static final Logger LOG = Logger.getLogger(AppInitListener.class.getName());

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		try {
			HibernateUtil.getSessionFactory();
			seed();
		} catch (RuntimeException e) {
			LOG.log(Level.SEVERE, "Startup failed. Check that MySQL is running and the DB settings are right.", e);
			throw e;
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		HibernateUtil.shutdown();
	}

	private void seed() {
		RoleDao roles = new RoleDao();
		for (String name : new String[] { "ADMIN", "HR", "EMPLOYEE" }) {
			if (roles.findByName(name) == null) {
				roles.save(new Role(name));
			}
		}

		DepartmentDao departments = new DepartmentDao();
		if (departments.count() == 0) {
			for (String name : new String[] { "Engineering", "Human Resources", "Finance", "Sales" }) {
				departments.save(new Department(name));
			}
		}

		UserDao users = new UserDao();
		if (users.count() == 0) {
			String password = System.getenv("EMS_ADMIN_PASSWORD");
			if (password == null || password.length() < 8) {
				password = "admin12345";
			}
			User admin = new User();
			admin.setUsername("admin");
			admin.setPassword(PasswordUtil.hash(password));
			admin.getRoles().add(roles.findByName("ADMIN"));
			users.save(admin);
			LOG.warning("Created first login: username 'admin'. Change the password after logging in.");
		}
	}
}
