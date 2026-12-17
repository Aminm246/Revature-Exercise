package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.model.Customer;

// INTEGRATION test: talks to the real MySQL database, so it proves the row locking (FOR UPDATE)
// and the lock ordering in transfer() really work when many threads hit the same accounts.
// It also checks that a Savings account opens with its opening deposit recorded.
class BankingConcurrencyIntegrationTest {

	// A task that is allowed to throw checked exceptions (Runnable is not).
	private interface BankTask {
		void run() throws Exception;
	}

	private static BankingOperations bank;
	private static int customerId;
	private static long accountA;
	private static long accountB;
	private static long accountS; // a Savings account opened with exactly the $5.00 minimum

	@BeforeAll
	static void createTestData() throws Exception {
		// Skip (not fail) the whole class when MySQL is not running or not configured.
		boolean databaseAvailable;
		try (Connection conn = DBConnection.getConnection()) {
			databaseAvailable = conn != null;
		} catch (SQLException e) {
			databaseAvailable = false;
		}
		assumeTrue(databaseAvailable, "MySQL is not available, skipping the integration test");

		bank = new BankingOperations();

		// A unique email each run, so the "email must be unique" rule never blocks the
		// test.
		String email = "concurrency." + System.nanoTime() + "@test.com";
		Customer customer = bank.createCustomer("Concurrency Tester", email, "1112223333");
		customerId = customer.getCustomerId();

		// Current accounts can open with an opening deposit of 0.
		accountA = bank.createAccount(customerId, "Current", BigDecimal.ZERO).getAccountNumber();
		accountB = bank.createAccount(customerId, "Current", BigDecimal.ZERO).getAccountNumber();
		bank.deposit(accountA, new BigDecimal("1000.00"));
		bank.deposit(accountB, new BigDecimal("1000.00"));

		// A Savings account must open with at least $5.00.
		accountS = bank.createAccount(customerId, "Savings", new BigDecimal("5.00")).getAccountNumber();
	}

	// Deletes the test data. Order matters: transactions first, then accounts, then
	// the customer
	// (the foreign keys would block deleting a parent row that still has children).
	@AfterAll
	static void deleteTestData() throws SQLException {
		if (bank == null) {
			return; // the test was skipped, so nothing was created
		}
		try (Connection conn = DBConnection.getConnection()) {
			run(conn, "DELETE FROM transactions WHERE account_number IN (?, ?, ?)", accountA, accountB, accountS);
			run(conn, "DELETE FROM accounts WHERE customer_id = ?", customerId);
			run(conn, "DELETE FROM customers WHERE customer_id = ?", customerId);
		}
	}

	private static void run(Connection conn, String sql, Object... values) throws SQLException {
		try (PreparedStatement ps = conn.prepareStatement(sql)) {
			for (int i = 0; i < values.length; i++) {
				ps.setObject(i + 1, values[i]);
			}
			ps.executeUpdate();
		}
	}

	// Runs the task in many threads that all start at the same moment.
	private void runInParallel(int threads, BankTask task) throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		CountDownLatch startingGate = new CountDownLatch(1);
		List<Future<?>> results = new ArrayList<>();

		for (int i = 0; i < threads; i++) {
			results.add(pool.submit(() -> {
				startingGate.await(); // wait until every thread is ready
				task.run();
				return null;
			}));
		}

		startingGate.countDown(); // open the gate
		try {
			for (Future<?> result : results) {
				result.get(60, TimeUnit.SECONDS); // rethrows any exception, including a database deadlock
			}
		} finally {
			pool.shutdown();
		}
	}

	@Test
	void tenSimultaneousDepositsAreAllAppliedAndRecorded() throws Exception {
		BigDecimal before = bank.getAccount(accountA).getBalance();

		runInParallel(10, () -> bank.deposit(accountA, new BigDecimal("10.00")));

		BigDecimal after = bank.getAccount(accountA).getBalance();
		// If row locking failed, some updates would overwrite each other and the gain
		// would be below 100.00.
		assertEquals(0, after.subtract(before).compareTo(new BigDecimal("100.00")));

		// 1 starting deposit + 10 new ones = 11 DEPOSIT rows in the history.
		int depositRows = bank.filterByType(bank.getTransactionHistory(accountA), "DEPOSIT").size();
		assertEquals(11, depositRows);
	}

	@Test
	void oppositeTransfersAtTheSameTimeDoNotDeadlockOrChangeTheTotal() throws Exception {
		BigDecimal totalBefore = bank.getAccount(accountA).getBalance().add(bank.getAccount(accountB).getBalance());
		AtomicInteger counter = new AtomicInteger();

		// Even-numbered threads send A to B, odd-numbered threads send B to A, all at
		// once.
		// transfer() always locks the lower account number first, so they cannot wait
		// on each other forever.
		runInParallel(20, () -> {
			if (counter.getAndIncrement() % 2 == 0) {
				bank.transfer(accountA, accountB, new BigDecimal("5.00"));
			} else {
				bank.transfer(accountB, accountA, new BigDecimal("5.00"));
			}
		});

		BigDecimal totalAfter = bank.getAccount(accountA).getBalance().add(bank.getAccount(accountB).getBalance());
		// Money moved between the two accounts, but none was created or destroyed.
		assertEquals(0, totalBefore.compareTo(totalAfter));
	}

	// The opening deposit must become the starting balance AND appear once in the
	// history.
	@Test
	void savingsAccountOpensWithItsOpeningDepositRecorded() throws Exception {
		assertEquals(0, bank.getAccount(accountS).getBalance().compareTo(new BigDecimal("5.00")));
		assertEquals(1, bank.filterByType(bank.getTransactionHistory(accountS), "DEPOSIT").size());
	}

	// A Savings account sitting at the $5.00 minimum cannot be withdrawn from at
	// all.
	@Test
	void savingsAccountAtTheMinimumRejectsAnyWithdrawal() {
		assertThrows(InsufficientBalanceException.class, () -> bank.withdraw(accountS, new BigDecimal("1.00")));
	}
}