package util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Blocks a username for 10 minutes after 5 failed logins (in memory, per server). */
public final class LoginThrottle {
	private static final int MAX_FAILURES = 5;
	private static final long WINDOW_MS = 10 * 60 * 1000L;
	private static final Map<String, long[]> STATE = new ConcurrentHashMap<>(); // {count, firstFailureAt}

	private LoginThrottle() {
	}

	public static boolean isBlocked(String key) {
		long[] s = STATE.get(key);
		if (s == null) {
			return false;
		}
		if (System.currentTimeMillis() - s[1] > WINDOW_MS) {
			STATE.remove(key);
			return false;
		}
		return s[0] >= MAX_FAILURES;
	}

	public static void failure(String key) {
		long now = System.currentTimeMillis();
		STATE.compute(key, (k, s) -> {
			if (s == null || now - s[1] > WINDOW_MS) {
				return new long[] { 1, now };
			}
			s[0]++;
			return s;
		});
	}

	public static void success(String key) {
		STATE.remove(key);
	}
}
