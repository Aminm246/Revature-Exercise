package com.banking.exception;

public class InvalidAccountException extends Exception {
	// Thrown when an account number does not exist in the system.
	public InvalidAccountException(String message) {
		super(message);
	}
}
