package com.banking.operations;

// Static imports: let us write assertEquals(...) instead of Assertions.assertEquals(...).
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.model.Transaction;

// Tests the parts of BankingOperations that need no database:
// the lambda and stream methods, and the rules checked BEFORE a connection opens.
class BankingOperationsTest {

	// The object being tested.
	private BankingOperations bank;

	// A small, fixed list of transactions that the tests use as input.
	private List<Transaction> sample;

	// @BeforeEach runs before EVERY test, so each test starts with a fresh,
	// identical setup.
	@BeforeEach
	void setUp() {
		bank = new BankingOperations();
		LocalDateTime now = LocalDateTime.now();

		// Two deposits (100 + 50) and one withdrawal (30).
		// Constructor order: id, accountNumber, type, amount, reference, date.
		sample = Arrays.asList(new Transaction(1, 1001L, "DEPOSIT", new BigDecimal("100.00"), null, now),
				new Transaction(2, 1001L, "DEPOSIT", new BigDecimal("50.00"), null, now),
				new Transaction(3, 1001L, "WITHDRAWAL", new BigDecimal("30.00"), null, now));
	}

	// ------------------------------------------------- lambda and stream methods

	@Test
	void filterByTypeKeepsOnlyMatchingTransactions() {
		List<Transaction> deposits = bank.filterByType(sample, "DEPOSIT");
		// assertEquals(expected, actual): the test fails if the two values differ.
		assertEquals(2, deposits.size());
	}

	@Test
	void filterByTypeIgnoresUpperOrLowerCase() {
		assertEquals(1, bank.filterByType(sample, "withdrawal").size());
	}

	@Test
	void filterByTypeReturnsEmptyListWhenNothingMatches() {
		assertEquals(0, bank.filterByType(sample, "TRANSFER").size());
	}

	@Test
	void filterByTypeOnEmptyListReturnsEmptyList() {
		assertEquals(0, bank.filterByType(new ArrayList<>(), "DEPOSIT").size());
	}

	@Test
	void summarizeByTypeAddsUpAmountsPerType() {
		Map<String, BigDecimal> summary = bank.summarizeByType(sample);
		// BigDecimal is compared with compareTo: it returns 0 when the values are
		// equal,
		// while equals would also compare the scale (150.0 vs 150.00 would differ).
		assertEquals(0, summary.get("DEPOSIT").compareTo(new BigDecimal("150.00")));
		assertEquals(0, summary.get("WITHDRAWAL").compareTo(new BigDecimal("30.00")));
	}

	@Test
	void summarizeByTypeOnEmptyListReturnsEmptyMap() {
		assertTrue(bank.summarizeByType(new ArrayList<>()).isEmpty());
	}

	// ------------------------------------- rules checked before any connection
	// opens

	// Validation rule 7: sender and receiver must be different.
	@Test
	void transferToSameAccountIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.transfer(1001L, 1001L, new BigDecimal("10.00")));
	}

	@Test
	void createAccountWithUnknownTypeIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createAccount(1, "Gold", new BigDecimal("10.00")));
	}

	// A Savings account needs an opening deposit of at least $5.00.
	@Test
	void createSavingsAccountBelowMinimumOpeningDepositIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createAccount(1, "Savings", new BigDecimal("4.99")));
	}

	// Opening a Savings account with nothing is not allowed (only Current accounts
	// can open with 0).
	@Test
	void createSavingsAccountWithZeroOpeningDepositIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createAccount(1, "Savings", BigDecimal.ZERO));
	}

	@Test
	void createCurrentAccountWithNegativeOpeningDepositIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createAccount(1, "Current", new BigDecimal("-1.00")));
	}

	@Test
	void createAccountWithNullOpeningDepositIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createAccount(1, "Current", null));
	}

	@Test
	void createCustomerWithBlankNameIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createCustomer("   ", "a@mail.com", "1112223333"));
	}

	@Test
	void createCustomerWithNullEmailIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createCustomer("Ann Lee", null, "1112223333"));
	}

	@Test
	void createCustomerWithBadEmailIsRejected() {
		assertThrows(IllegalArgumentException.class,
				() -> bank.createCustomer("Ann Lee", "not-an-email", "1112223333"));
	}

	@Test
	void createCustomerWithShortPhoneIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> bank.createCustomer("Ann Lee", "ann@mail.com", "111"));
	}
}