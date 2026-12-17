package com.banking.model;

// Static import: lets us write assertEquals(...) instead of Assertions.assertEquals(...).
// The * imports every assertion method (assertEquals, assertThrows, and so on).
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;

// Tests for the account classes (Account, SavingsAccount, CurrentAccount).
// Each @Test method checks ONE behavior, so a failure tells you exactly what broke.
// No database is needed: these tests only use in-memory objects.
class AccountTest {

	// The two objects being tested. Account is abstract, so we test through its
	// subclasses.
	private SavingsAccount savings;
	private CurrentAccount current;

	// @BeforeEach runs before EVERY test, so each test starts with fresh accounts.
	@BeforeEach
	void setUp() {
		// Constructor for NEW accounts: (accountNumber, customerId). Balance starts at
		// zero.
		savings = new SavingsAccount(1001L, 1);
		current = new CurrentAccount(2001L, 1);
	}

	// Scenario 2: a brand-new account must start with a zero balance.
	@Test
	void newAccountStartsWithZeroBalance() {
		// BigDecimal is compared with compareTo: it returns 0 when the values are
		// equal.
		assertEquals(0, savings.getBalance().compareTo(BigDecimal.ZERO));
	}

	// The subclasses pass "Savings" / "Current" to the parent, so the caller never
	// types the type.
	@Test
	void accountTypesAreSetAutomatically() {
		assertEquals("Savings", savings.getAccountType());
		assertEquals("Current", current.getAccountType());
	}

	// Validation rule 4 (happy path): a valid deposit adds to the balance.
	@Test
	void depositIncreasesBalance() {
		current.deposit(new BigDecimal("100.00"));
		assertEquals(0, current.getBalance().compareTo(new BigDecimal("100.00")));
	}

	// Validation rule 4: a deposit of zero must be rejected.
	@Test
	void depositOfZeroIsRejected() {
		// assertThrows passes only if the code inside the lambda throws that exact
		// exception type.
		assertThrows(IllegalArgumentException.class, () -> current.deposit(BigDecimal.ZERO));
	}

	// Validation rule 4: a negative deposit must be rejected too.
	@Test
	void depositOfNegativeAmountIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> current.deposit(new BigDecimal("-5")));
	}

	// Validation rule 6 (edge case): withdrawing EXACTLY the balance does not
	// exceed it, so it is allowed.
	@Test
	void currentAccountCanWithdrawFullBalance() throws InsufficientBalanceException {
		current.deposit(new BigDecimal("100.00"));
		current.withdraw(new BigDecimal("100.00"));
		assertEquals(0, current.getBalance().compareTo(BigDecimal.ZERO));
	}

	// Validation rule 6: withdrawing more than the balance must throw
	// InsufficientBalanceException.
	@Test
	void withdrawMoreThanBalanceIsRejected() {
		current.deposit(new BigDecimal("100.00"));
		assertThrows(InsufficientBalanceException.class, () -> current.withdraw(new BigDecimal("500.00")));
	}

	// Validation rule 5: a withdrawal of zero must be rejected.
	@Test
	void withdrawOfZeroIsRejected() {
		current.deposit(new BigDecimal("100.00"));
		assertThrows(IllegalArgumentException.class, () -> current.withdraw(BigDecimal.ZERO));
	}

	// Savings rule (method overriding): at least $5 must stay in the account.
	@Test
	void savingsMustKeepMinimumBalance() {
		savings.deposit(new BigDecimal("100.00"));
		// Withdrawing 96 would leave 4, which is below the $5 minimum, so it must be
		// rejected.
		assertThrows(InsufficientBalanceException.class, () -> savings.withdraw(new BigDecimal("96.00")));
		// A rejected withdrawal must not change the balance: it should still be 100.
		assertEquals(0, savings.getBalance().compareTo(new BigDecimal("100.00")));
	}

	// Savings rule (edge case): withdrawing down to exactly $5 is allowed.
	@Test
	void savingsAllowsWithdrawalDownToMinimum() throws InsufficientBalanceException {
		savings.deposit(new BigDecimal("100.00"));
		savings.withdraw(new BigDecimal("95.00")); // leaves exactly 5, which is allowed
		assertEquals(0, savings.getBalance().compareTo(new BigDecimal("5.00")));
	}

	// ------------------------------------------------------------- concurrency
	// These prove that "synchronized" protects the balance when many threads use
	// ONE account.
	// Without synchronized, they would fail randomly.

	// Runs the same task in many threads that all start at the same moment.
	// A CountDownLatch is a starting gate: threads wait at it until we open it.
	private void runInParallel(int threads, Runnable task) throws Exception {
		ExecutorService pool = Executors.newFixedThreadPool(threads);
		CountDownLatch startingGate = new CountDownLatch(1);
		List<Future<?>> results = new ArrayList<>();

		for (int i = 0; i < threads; i++) {
			results.add(pool.submit(() -> {
				try {
					startingGate.await(); // wait here until every thread is ready
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return;
				}
				task.run();
			}));
		}

		startingGate.countDown(); // open the gate: all threads start together
		try {
			for (Future<?> result : results) {
				result.get(30, TimeUnit.SECONDS); // wait for the thread; rethrows any exception it hit
			}
		} finally {
			pool.shutdown();
		}
	}

	@Test
	void simultaneousDepositsDoNotLoseMoney() throws Exception {
		// 20 threads x 500 deposits of 1.00 = exactly 10,000.00 if nothing is lost.
		runInParallel(20, () -> {
			for (int i = 0; i < 500; i++) {
				current.deposit(BigDecimal.ONE);
			}
		});

		assertEquals(0, current.getBalance().compareTo(new BigDecimal("10000")));
	}

	@Test
	void simultaneousWithdrawalsCannotOverdrawAnAccount() throws Exception {
		current.deposit(new BigDecimal("100.00"));
		AtomicInteger succeeded = new AtomicInteger(); // a thread-safe counter
		AtomicInteger rejected = new AtomicInteger();

		// 50 threads each try to withdraw 10.00 from 100.00, so exactly 10 can succeed.
		runInParallel(50, () -> {
			try {
				current.withdraw(new BigDecimal("10.00"));
				succeeded.incrementAndGet();
			} catch (InsufficientBalanceException e) {
				rejected.incrementAndGet();
			}
		});

		assertEquals(10, succeeded.get());
		assertEquals(40, rejected.get());
		assertEquals(0, current.getBalance().compareTo(BigDecimal.ZERO));
	}

	@Test
	void simultaneousSavingsWithdrawalsStillKeepTheMinimumBalance() throws Exception {
		savings.deposit(new BigDecimal("105.00"));
		AtomicInteger succeeded = new AtomicInteger();

		// 105 - (10 x 10) = 5, the minimum. An 11th withdrawal must be refused.
		runInParallel(30, () -> {
			try {
				savings.withdraw(new BigDecimal("10.00"));
				succeeded.incrementAndGet();
			} catch (InsufficientBalanceException e) {
				// expected for the threads that arrive after the limit is reached
			}
		});

		assertEquals(10, succeeded.get());
		assertEquals(0, savings.getBalance().compareTo(new BigDecimal("5.00")));
	}
}