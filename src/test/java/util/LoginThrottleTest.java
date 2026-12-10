package util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoginThrottleTest {

	@Test
	void blocksAfterFiveFailuresAndSuccessResets() {
		String key = "throttle-test-user";
		for (int i = 0; i < 4; i++) {
			LoginThrottle.failure(key);
		}
		assertFalse(LoginThrottle.isBlocked(key));
		LoginThrottle.failure(key);
		assertTrue(LoginThrottle.isBlocked(key));
		LoginThrottle.success(key);
		assertFalse(LoginThrottle.isBlocked(key));
	}
}
