package congi;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/** One SessionFactory for the whole application (built lazily, closed on shutdown). */
public class HibernateUtil {

	private static SessionFactory sessionFactory;

	public static synchronized SessionFactory getSessionFactory() {
		if (sessionFactory == null) {
			Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
			override(cfg, "EMS_DB_URL", "hibernate.connection.url");
			override(cfg, "EMS_DB_USER", "hibernate.connection.username");
			override(cfg, "EMS_DB_PASSWORD", "hibernate.connection.password");
			sessionFactory = cfg.buildSessionFactory();
		}
		return sessionFactory;
	}

	private static void override(Configuration cfg, String env, String property) {
		String value = System.getenv(env);
		if (value != null && !value.isEmpty()) {
			cfg.setProperty(property, value);
		}
	}

	public static synchronized void shutdown() {
		if (sessionFactory != null) {
			sessionFactory.close();
			sessionFactory = null;
		}
	}
}
