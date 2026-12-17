package com.banking.exception;
//Thrown when a withdrawal or transfer asks for more money than the account holds.
public class InsufficientBalanceException extends Exception {
	
	public InsufficientBalanceException(String message) {
		super(message);
	}

}
