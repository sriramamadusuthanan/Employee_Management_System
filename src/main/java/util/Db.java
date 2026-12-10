package util;

import org.hibernate.exception.ConstraintViolationException;

public final class Db {
	private Db() {
	}

	/** true if the exception (or any cause) is a unique/foreign-key violation */
	public static boolean isConstraintViolation(Throwable t) {
		while (t != null) {
			if (t instanceof ConstraintViolationException) {
				return true;
			}
			t = t.getCause();
		}
		return false;
	}
}
