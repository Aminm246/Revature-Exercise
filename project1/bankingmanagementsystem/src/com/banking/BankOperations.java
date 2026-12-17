package com.banking;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;

// Lists everything the bank can do. The interface says WHAT is supported;
// BankingOperations says HOW (this is abstraction).
public interface BankOperations {

	Customer createCustomer(String name, String email, String phone) throws SQLException;

	Customer getCustomer(int customerId) throws SQLException;

	// A Savings account must open with at least $5.00. A Current account can open
	// with $0.00 or more.
	Account createAccount(int customerId, String accountType, BigDecimal initialDeposit) throws SQLException;

	Account getAccount(long accountNumber) throws InvalidAccountException, SQLException;

	void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException;

	void withdraw(long accountNumber, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, SQLException;

	void transfer(long fromAccount, long toAccount, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, SQLException;

	List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException;

	// These two work on a list that is already loaded, so they need no database and
	// are easy to unit test.
	List<Transaction> filterByType(List<Transaction> transactions, String type);

	Map<String, BigDecimal> summarizeByType(List<Transaction> transactions);
}