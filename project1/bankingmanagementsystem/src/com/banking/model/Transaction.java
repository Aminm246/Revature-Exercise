package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Represents one row of the transactions table: one deposit, withdrawal or transfer entry.
public class Transaction {
	private int transactionId;
	private long accountNumber;
	private String transactionType;        // DEPOSIT, WITHDRAWAL or TRANSFER
	private BigDecimal amount;
	private String transactionReference;   // links both sides of a transfer (null otherwise)
	private LocalDateTime transactionDate; // date AND time, matching the TIMESTAMP column

	// NEW transaction: no ID yet (MySQL creates it) and the date is "right now".
	public Transaction(long accountNumber, String transactionType, BigDecimal amount, String transactionReference) {
		this(0, accountNumber, transactionType, amount, transactionReference, LocalDateTime.now());
	}

	// EXISTING transaction read from the database.
	public Transaction(int transactionId, long accountNumber, String transactionType, BigDecimal amount,
			String transactionReference, LocalDateTime transactionDate) {
		this.transactionId = transactionId;
		this.accountNumber = accountNumber;
		this.transactionType = transactionType;
		this.amount = amount;
		this.transactionReference = transactionReference;
		this.transactionDate = transactionDate;
	}

	public int getTransactionId() { return transactionId; }
	public long getAccountNumber() { return accountNumber; }
	public String getTransactionType() { return transactionType; }
	public BigDecimal getAmount() { return amount; }
	public String getTransactionReference() { return transactionReference; }
	public LocalDateTime getTransactionDate() { return transactionDate; }

	// One readable line per transaction for the history screen.
	@Override
	public String toString() {
		return transactionDate + " | " + transactionType + " | " + amount
				+ " | Ref: " + (transactionReference == null ? "-" : transactionReference);
	}
}