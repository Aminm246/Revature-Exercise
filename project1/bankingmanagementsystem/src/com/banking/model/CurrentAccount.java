package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// A current account follows the normal Account rules, so it only supplies its type.
public class CurrentAccount extends Account {

	// Opens a NEW current account (balance starts at zero).
	public CurrentAccount(long accountNumber, int customerId) {
		super(accountNumber, customerId, "Current");
	}

	// Loads an EXISTING current account from the database.
	public CurrentAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate createdDate) {
		super(accountNumber, customerId, "Current", balance, createdDate);
	}
}