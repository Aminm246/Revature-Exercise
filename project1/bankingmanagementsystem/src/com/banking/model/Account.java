package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.banking.exception.InsufficientBalanceException;

// Base class for every account. It is abstract because a bank only holds Savings or Current accounts.
// Methods that read or change the balance are "synchronized": only one thread at a time can run them
// on the same Account object, so simultaneous deposits and withdrawals cannot lose or double-spend money.
public abstract class Account {
	private long accountNumber;
	private int customerId;
	private String accountType;
	private BigDecimal balance; // BigDecimal avoids the rounding errors that double has with money
	private LocalDate createdDate;

	// Constructor 2: loads an EXISTING account (balance and date already known).
	public Account(long accountNumber, int customerId, String accountType, BigDecimal balance, LocalDate createdDate) {
		this.accountNumber = accountNumber;
		this.customerId = customerId;
		this.accountType = accountType;
		this.balance = balance;
		this.createdDate = createdDate;
	}

	// Constructor 1: opens a NEW account with a zero balance and today's date.
	// It calls the longer constructor above with those default values.
	public Account(long accountNumber, int customerId, String accountType) {
		this(accountNumber, customerId, accountType, BigDecimal.ZERO, LocalDate.now());
	}

	// Validation rule 4: a deposit must be greater than zero.
	// synchronized = the read-add-write of the balance happens as one uninterrupted
	// step.
	public synchronized void deposit(BigDecimal amount) {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Deposit must be greater than zero.");
		}
		// BigDecimal never changes itself, so we store the NEW value back into balance.
		this.balance = balance.add(amount);
	}

	// Validation rules 5 and 6: amount must be above zero and cannot exceed the
	// balance.
	// synchronized is essential: "check the balance, then subtract" must not be
	// interrupted,
	// or two threads could both pass the check and overdraw the account.
	// SavingsAccount overrides this method to add its own rule.
	public synchronized void withdraw(BigDecimal amount) throws InsufficientBalanceException {
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Withdrawal must be greater than zero.");
		}
		if (amount.compareTo(balance) > 0) {
			throw new InsufficientBalanceException(
					"Withdrawal cannot be more than the balance. Your balance is: " + balance);
		}
		this.balance = balance.subtract(amount);
	}

	@Override
	public synchronized String toString() {
		return "Account Number: " + accountNumber + "\n" + "Customer Id: " + customerId + "\n" + "Account Type: "
				+ accountType + "\n" + "Balance: " + balance + "\n" + "Created Date: " + createdDate;
	}

	// Getters only. There is no setBalance, so the balance can only change through
	// deposit and withdraw.
	public long getAccountNumber() {
		return accountNumber;
	}

	public int getCustomerId() {
		return customerId;
	}

	public String getAccountType() {
		return accountType;
	}

	public LocalDate getCreatedDate() {
		return createdDate;
	}

	// synchronized so a thread always sees the latest balance, never a stale copy.
	public synchronized BigDecimal getBalance() {
		return balance;
	}
}