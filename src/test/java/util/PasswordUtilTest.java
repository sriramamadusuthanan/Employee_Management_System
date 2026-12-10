package util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

	@Test
	void hashedPasswordMatchesOriginalOnly() {
		String hash = PasswordUtil.hash("secret123");
		assertTrue(PasswordUtil.matches("secret123", hash));
		assertFalse(PasswordUtil.matches("wrong", hash));
	}

	@Test
	void samePasswordGivesDifferentHashes() {
		assertNotEquals(PasswordUtil.hash("secret123"), PasswordUtil.hash("secret123"));
	}

	@Test
	void invalidStoredHashDoesNotMatch() {
		assertFalse(PasswordUtil.matches("secret123", "not-a-bcrypt-hash"));
	}
}
