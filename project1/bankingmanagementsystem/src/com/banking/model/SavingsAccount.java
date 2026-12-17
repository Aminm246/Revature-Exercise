package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;

public class SavingsAccount extends Account {

	// Savings rule: at least $5 must always stay in the account, and a new account
	// must open with at least $5.
	// "static final" means one shared value that never changes (a constant).
	// It is public so BankingOperations can check the opening deposit against the
	// same value.
	public static final BigDecimal MINIMUM_BALANCE = new BigDecimal("5.00");

	// Opens a NEW savings account (balance starts at zero).
	public SavingsAccount(long accountNumber, int customerId) {
		super(accountNumber, customerId, "Savings");
	}

	// Loads an EXISTING savings account from the database.
	public SavingsAccount(long accountNumber, int customerId, BigDecimal balance, LocalDate createdDate) {
		super(accountNumber, customerId, "Savings", balance, createdDate);
	}

	// Method overriding: same method as Account.withdraw, with an extra
	// savings-only rule.
	// synchronized: the minimum-balance check and the deduction must happen as one
	// step.
	// A thread can safely re-enter a synchronized method of the same object, so
	// calling
	// super.withdraw (also synchronized) from here does not cause a deadlock.
	@Override
	public synchronized void withdraw(BigDecimal amount) throws InsufficientBalanceException {
		// What would be left after this withdrawal?
		BigDecimal remaining = getBalance().subtract(amount);

		// compareTo gives a negative number when remaining < MINIMUM_BALANCE.
		if (remaining.compareTo(MINIMUM_BALANCE) < 0) {
			throw new InsufficientBalanceException("A savings account must keep a minimum balance of $"
					+ MINIMUM_BALANCE + ". Current balance: $" + getBalance());
		}

		// The savings rule passed, so Account.withdraw does the normal checks and
		// deducts the money.
		super.withdraw(amount);
	}
}