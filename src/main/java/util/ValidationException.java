package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thrown by services when user input is not acceptable. Carries messages that are safe to show. */
public class ValidationException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	private final List<String> errors;

	public ValidationException(String message) {
		super(message);
		this.errors = Collections.singletonList(message);
	}

	public ValidationException(List<String> errors) {
		super(String.join("; ", errors));
		this.errors = new ArrayList<>(errors);
	}

	public List<String> getErrors() {
		return errors;
	}
}
