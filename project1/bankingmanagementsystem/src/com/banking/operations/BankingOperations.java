package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.InputUtility;

// The business logic: validates input, talks to MySQL with JDBC, and logs what happens.
// Money rules (zero amounts, overdraft, savings minimum) live in the Account classes and are reused here.
public class BankingOperations implements BankOperations {

	private static final Logger logger = LoggerFactory.getLogger(BankingOperations.class);

	// ---------------------------------------------------------------- CUSTOMERS

	@Override
	public Customer createCustomer(String name, String email, String phone) throws SQLException {
		// Validate EVERYTHING before opening a connection, so bad data never reaches
		// the database.
		// The same rules are used by InputUtility at the console, so this is a safety
		// net.
		if (!InputUtility.isValidName(name)) {
			throw new IllegalArgumentException(
					"Invalid name. Use 2 to 100 letters (spaces, apostrophes, hyphens, periods allowed).");
		}
		if (!InputUtility.isValidEmail(email)) {
			throw new IllegalArgumentException("Invalid email. Use the format name@domain.com.");
		}
		if (!InputUtility.isValidPhone(phone)) {
			throw new IllegalArgumentException("Invalid phone. Enter 10 to 14 digits, with an optional leading +.");
		}
		// Store the cleaned-up versions: trimmed name, lower-case email, digits-only
		// phone.
		name = name.trim();
		email = InputUtility.normalizeEmail(email);
		phone = InputUtility.normalizePhone(phone);

		// try-with-resources closes the connection automatically, even if an error
		// happens.
		try (Connection conn = DBConnection.getConnection()) {

			// Validation rule 1: email must be unique.
			if (exists(conn, "SELECT 1 FROM customers WHERE email = ?", email)) {
				logger.warn("Customer creation rejected: email already registered");
				throw new IllegalArgumentException("A customer with this email already exists.");
			}

			String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
			// RETURN_GENERATED_KEYS lets us read the auto-generated customer_id afterwards.
			try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				// PreparedStatement fills each ? safely, which prevents SQL injection.
				ps.setString(1, name);
				ps.setString(2, email);
				ps.setString(3, phone);
				ps.executeUpdate(); // executeUpdate is used for INSERT, UPDATE and DELETE

				try (ResultSet keys = ps.getGeneratedKeys()) {
					if (keys.next()) {
						int id = keys.getInt(1);
						logger.info("Customer created with ID {}", id);
						return new Customer(id, name, email, phone);
					}
				}
			}
			throw new SQLException("Customer was saved but no ID was returned.");
		} catch (SQLException e) {
			logger.error("Database error while creating a customer", e);
			throw e;
		}
	}

	@Override
	public Customer getCustomer(int customerId) throws SQLException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
		try (Connection conn = DBConnection.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, customerId);
			// executeQuery is used for SELECT and returns a ResultSet (the rows found).
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return new Customer(rs.getInt("customer_id"), rs.getString("customer_name"), rs.getString("email"),
							rs.getString("phone"));
				}
			}
			logger.warn("Customer lookup failed: ID {} not found", customerId);
			throw new IllegalArgumentException("No customer found with ID " + customerId);
		} catch (SQLException e) {
			logger.error("Database error while looking up customer {}", customerId, e);
			throw e;
		}
	}

	// ----------------------------------------------------------------- ACCOUNTS

	@Override
	public Account createAccount(int customerId, String accountType, BigDecimal initialDeposit) throws SQLException {
		// Accepts "savings" or "SAVINGS" and returns "Savings". Throws
		// IllegalArgumentException for anything else.
		String type = InputUtility.normalizeAccountType(accountType);

		// Validate the opening deposit BEFORE opening a connection, so bad data never
		// reaches the database.
		if (initialDeposit == null || initialDeposit.signum() < 0) {
			throw new IllegalArgumentException("Opening deposit cannot be negative.");
		}
		// signum() is 1 for a positive number. isValidAmount also checks it fits the
		// DECIMAL(12,2) column.
		if (initialDeposit.signum() > 0 && !InputUtility.isValidAmount(initialDeposit)) {
			throw new IllegalArgumentException("Opening deposit is too large.");
		}
		// stripTrailingZeros lets 5.000 count as 5, so only real extra decimals are
		// rejected.
		if (initialDeposit.stripTrailingZeros().scale() > 2) {
			throw new IllegalArgumentException("Opening deposit can have at most 2 decimal places.");
		}
		// A Savings account must open with at least the minimum balance. A Current
		// account can open with 0.
		if (type.equals("Savings") && initialDeposit.compareTo(SavingsAccount.MINIMUM_BALANCE) < 0) {
			logger.warn("Savings account creation rejected: opening deposit is below the minimum");
			throw new IllegalArgumentException(
					"A Savings account needs an opening deposit of at least $" + SavingsAccount.MINIMUM_BALANCE + ".");
		}

		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			// Auto-commit OFF: the account and its opening deposit are saved together or
			// not at all.
			conn.setAutoCommit(false);

			// Validation rule 3: an account can only be created for an existing customer.
			if (!exists(conn, "SELECT 1 FROM customers WHERE customer_id = ?", customerId)) {
				logger.warn("Account creation rejected: customer {} does not exist", customerId);
				throw new IllegalArgumentException("No customer found with ID " + customerId);
			}

			// Validation rule 2: keep generating until the number is not already used.
			long accountNumber;
			do {
				accountNumber = AccountNumberGenerator.generate();
			} while (exists(conn, "SELECT 1 FROM accounts WHERE account_number = ?", accountNumber));

			// Polymorphism: the variable type is Account, the object is Savings or Current.
			Account account = type.equals("Savings") ? new SavingsAccount(accountNumber, customerId)
					: new CurrentAccount(accountNumber, customerId);

			// The new account starts at zero, so the opening deposit becomes its starting
			// balance.
			// A $0 opening deposit (Current accounts only) is skipped, because deposit()
			// rejects zero.
			boolean hasOpeningDeposit = initialDeposit.signum() > 0;
			if (hasOpeningDeposit) {
				account.deposit(initialDeposit);
			}

			String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
					+ "VALUES (?, ?, ?, ?, ?)";
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setLong(1, account.getAccountNumber());
				ps.setInt(2, account.getCustomerId());
				ps.setString(3, account.getAccountType());
				ps.setBigDecimal(4, account.getBalance());
				ps.setDate(5, Date.valueOf(account.getCreatedDate())); // LocalDate -> SQL date
				ps.executeUpdate();
			}

			// Validation rule 10: the opening deposit is recorded like any other deposit.
			// The account row is inserted first, because the transaction row points to it
			// (foreign key).
			if (hasOpeningDeposit) {
				insertTransaction(conn, new Transaction(accountNumber, "DEPOSIT", initialDeposit, null));
			}

			conn.commit(); // make the account and the deposit permanent together
			logger.info("{} account {} created for customer {} with opening deposit {}", type, accountNumber,
					customerId, initialDeposit);
			return account;
		} catch (SQLException e) {
			rollbackQuietly(conn);
			logger.error("Database error while creating an account. Rolled back.", e);
			throw e;
		} catch (RuntimeException e) {
			// The reason was already logged where it was thrown, so we only undo the
			// changes here.
			rollbackQuietly(conn);
			throw e;
		} finally {
			closeQuietly(conn);
		}
	}

	@Override
	public Account getAccount(long accountNumber) throws InvalidAccountException, SQLException {
		try (Connection conn = DBConnection.getConnection()) {
			return loadAccount(conn, accountNumber, false);
		} catch (SQLException e) {
			logger.error("Database error while loading account {}", accountNumber, e);
			throw e;
		}
	}

	// --------------------------------------------------- DEPOSIT AND WITHDRAWAL

	@Override
	public void deposit(long accountNumber, BigDecimal amount) throws InvalidAccountException, SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			// Auto-commit OFF: the balance update and the transaction record are saved
			// together or not at all.
			conn.setAutoCommit(false);

			// lock = true adds FOR UPDATE, so two users can't change the same balance at
			// the same moment.
			Account account = loadAccount(conn, accountNumber, true);

			// The Account class enforces "deposit must be greater than zero".
			account.deposit(amount);

			updateBalance(conn, account);
			insertTransaction(conn, new Transaction(accountNumber, "DEPOSIT", amount, null));

			conn.commit(); // make both changes permanent
			logger.info("Deposit of {} completed on account {}", amount, accountNumber);

		} catch (SQLException e) {
			rollbackQuietly(conn);
			logger.error("Database error during deposit on account {}. Rolled back.", accountNumber, e);
			throw e;
		} catch (InvalidAccountException | RuntimeException e) {
			rollbackQuietly(conn);
			logger.warn("Deposit rejected on account {}: {}", accountNumber, e.getMessage());
			throw e;
		} finally {
			closeQuietly(conn);
		}
	}

	@Override
	public void withdraw(long accountNumber, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			Account account = loadAccount(conn, accountNumber, true);

			// Polymorphism: for a SavingsAccount this runs the savings version (minimum $5
			// rule).
			account.withdraw(amount);

			updateBalance(conn, account);
			insertTransaction(conn, new Transaction(accountNumber, "WITHDRAWAL", amount, null));

			conn.commit();
			logger.info("Withdrawal of {} completed on account {}", amount, accountNumber);

		} catch (SQLException e) {
			rollbackQuietly(conn);
			logger.error("Database error during withdrawal on account {}. Rolled back.", accountNumber, e);
			throw e;
		} catch (InvalidAccountException | InsufficientBalanceException | RuntimeException e) {
			rollbackQuietly(conn);
			logger.warn("Withdrawal rejected on account {}: {}", accountNumber, e.getMessage());
			throw e;
		} finally {
			closeQuietly(conn);
		}
	}

	// ------------------------------------------------------------ FUND TRANSFER

	@Override
	public void transfer(long fromAccount, long toAccount, BigDecimal amount)
			throws InvalidAccountException, InsufficientBalanceException, SQLException {

		// Validation rule 7: sender and receiver must be different.
		if (fromAccount == toAccount) {
			logger.warn("Transfer rejected: sender and receiver are the same account {}", fromAccount);
			throw new IllegalArgumentException("Sender and receiver accounts must be different.");
		}

		Connection conn = null;
		try {
			// ONE connection and ONE transaction for the whole transfer (validation rule
			// 9).
			conn = DBConnection.getConnection();
			conn.setAutoCommit(false);

			// Always lock the lower account number first. If two opposite transfers (A to B
			// and B to A)
			// run at once, both lock in the same order, so they can't get stuck waiting for
			// each other.
			long first = Math.min(fromAccount, toAccount);
			long second = Math.max(fromAccount, toAccount);
			Account firstAccount = loadAccount(conn, first, true); // rule 8: throws if it doesn't exist
			Account secondAccount = loadAccount(conn, second, true);

			Account sender = (first == fromAccount) ? firstAccount : secondAccount;
			Account receiver = (first == fromAccount) ? secondAccount : firstAccount;

			// Apply the money rules in memory first. If either one fails, nothing was
			// written yet.
			sender.withdraw(amount);
			receiver.deposit(amount);

			// Now write both balance updates...
			updateBalance(conn, sender);
			updateBalance(conn, receiver);

			// ...and both history rows. The shared reference links the two sides of the
			// transfer.
			// The sender row is negative (money out) and the receiver row is positive
			// (money in).
			String reference = "TRF-" + UUID.randomUUID();
			insertTransaction(conn, new Transaction(fromAccount, "TRANSFER", amount.negate(), reference));
			insertTransaction(conn, new Transaction(toAccount, "TRANSFER", amount, reference));

			conn.commit(); // all four changes become permanent together
			logger.info("Transfer {} committed: {} from account {} to account {}", reference, amount, fromAccount,
					toAccount);

		} catch (SQLException e) {
			rollbackQuietly(conn); // undo EVERYTHING done in this transaction
			logger.error("Database error during transfer from {} to {}. Rolled back.", fromAccount, toAccount, e);
			throw e;
		} catch (InvalidAccountException | InsufficientBalanceException | RuntimeException e) {
			rollbackQuietly(conn);
			logger.warn("Transfer from {} to {} rejected: {}", fromAccount, toAccount, e.getMessage());
			throw e;
		} finally {
			closeQuietly(conn);
		}
	}

	// ------------------------------------------------------ TRANSACTION HISTORY

	@Override
	public List<Transaction> getTransactionHistory(long accountNumber) throws InvalidAccountException, SQLException {
		// SQL JOIN: combines transactions with accounts, so only rows for a real
		// account are returned.
		String sql = "SELECT t.transaction_id, t.account_number, t.transaction_type, t.amount, "
				+ "t.transaction_reference, t.transaction_date "
				+ "FROM transactions t JOIN accounts a ON t.account_number = a.account_number "
				+ "WHERE a.account_number = ? " + "ORDER BY t.transaction_date DESC, t.transaction_id DESC";

		try (Connection conn = DBConnection.getConnection()) {
			loadAccount(conn, accountNumber, false); // throws InvalidAccountException if it doesn't exist

			List<Transaction> history = new ArrayList<>();
			try (PreparedStatement ps = conn.prepareStatement(sql)) {
				ps.setLong(1, accountNumber);
				try (ResultSet rs = ps.executeQuery()) {
					while (rs.next()) { // each loop = one row = one Transaction object
						history.add(new Transaction(rs.getInt("transaction_id"), rs.getLong("account_number"),
								rs.getString("transaction_type"), rs.getBigDecimal("amount"),
								rs.getString("transaction_reference"),
								rs.getTimestamp("transaction_date").toLocalDateTime()));
					}
				}
			}
			logger.info("Loaded {} transactions for account {}", history.size(), accountNumber);
			return history;
		} catch (SQLException e) {
			logger.error("Database error while loading history for account {}", accountNumber, e);
			throw e;
		}
	}

	// Lambda: keeps only the transactions whose type matches (for example
	// "DEPOSIT").
	@Override
	public List<Transaction> filterByType(List<Transaction> transactions, String type) {
		return transactions.stream().filter(t -> t.getTransactionType().equalsIgnoreCase(type))
				.collect(Collectors.toList());
	}

	// Stream: groups transactions by type and adds up the amounts in each group.
	// TreeMap keeps the types in alphabetical order for neat output.
	@Override
	public Map<String, BigDecimal> summarizeByType(List<Transaction> transactions) {
		return transactions.stream().collect(Collectors.groupingBy(Transaction::getTransactionType, TreeMap::new,
				Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)));
	}

	// ------------------------------------------------------------ HELPER METHODS
	// Private helpers keep the public methods short. They reuse the connection they
	// are given,
	// which is what lets deposit, withdraw and transfer run as ONE transaction.

	// Reads one account row and builds the right object (SavingsAccount or
	// CurrentAccount).
	// If lock is true, "FOR UPDATE" locks the row until commit or rollback.
	private Account loadAccount(Connection conn, long accountNumber, boolean lock)
			throws InvalidAccountException, SQLException {
		String sql = "SELECT account_number, customer_id, account_type, balance, created_date "
				+ "FROM accounts WHERE account_number = ?" + (lock ? " FOR UPDATE" : "");
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, accountNumber);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					logger.warn("Account {} does not exist", accountNumber);
					throw new InvalidAccountException("Account " + accountNumber + " does not exist.");
				}
				int customerId = rs.getInt("customer_id");
				String type = rs.getString("account_type");
				BigDecimal balance = rs.getBigDecimal("balance");
				LocalDate created = rs.getDate("created_date").toLocalDate();

				return "Savings".equalsIgnoreCase(type)
						? new SavingsAccount(accountNumber, customerId, balance, created)
						: new CurrentAccount(accountNumber, customerId, balance, created);
			}
		}
	}

	// Saves the account's current balance back to the database.
	private void updateBalance(Connection conn, Account account) throws SQLException {
		String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setBigDecimal(1, account.getBalance());
			ps.setLong(2, account.getAccountNumber());
			ps.executeUpdate();
		}
	}

	// Adds one row to the transactions table (validation rule 10: every operation
	// is recorded).
	private void insertTransaction(Connection conn, Transaction t) throws SQLException {
		String sql = "INSERT INTO transactions "
				+ "(account_number, transaction_type, amount, transaction_reference, transaction_date) "
				+ "VALUES (?, ?, ?, ?, ?)";
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, t.getAccountNumber());
			ps.setString(2, t.getTransactionType());
			ps.setBigDecimal(3, t.getAmount());
			ps.setString(4, t.getTransactionReference()); // null for deposits and withdrawals
			ps.setTimestamp(5, Timestamp.valueOf(t.getTransactionDate())); // LocalDateTime -> SQL timestamp
			ps.executeUpdate();
		}
	}

	// One shared "does this row exist?" check. The value can be a String, int or
	// long.
	private boolean exists(Connection conn, String sql, Object value) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setObject(1, value);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	// rollback() undoes every change made since the transaction started.
	private void rollbackQuietly(Connection conn) {
		if (conn == null) {
			return;
		}
		try {
			conn.rollback();
			logger.debug("Transaction rolled back");
		} catch (SQLException e) {
			logger.error("Rollback itself failed", e);
		}
	}

	private void closeQuietly(Connection conn) {
		if (conn == null) {
			return;
		}
		try {
			conn.setAutoCommit(true);
			conn.close();
		} catch (SQLException e) {
			logger.error("Could not close the database connection", e);
		}
	}
}