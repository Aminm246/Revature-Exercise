package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

// Tests the input rules in InputUtility. A @ParameterizedTest runs the same test once for EACH value
// in the list, so one short method checks many inputs. No database and no typing are needed.
class InputUtilityTest {

	// ---------------------------------------------------------------- names

	@ParameterizedTest
	@ValueSource(strings = { "Amin Mohamed", "Mary-Jane O'Neil", "J. R. Smith", "Li Wei", "  Ann Lee  " })
	void validNamesAreAccepted(String name) {
		assertTrue(InputUtility.isValidName(name));
	}

	@ParameterizedTest
	@ValueSource(strings = { "A", "", "   ", "Amin123", "123", "Bob@home", "-Amin", "Drop;Table" })
	void invalidNamesAreRejected(String name) {
		assertFalse(InputUtility.isValidName(name));
	}

	@Test
	void nullNameIsRejected() {
		assertFalse(InputUtility.isValidName(null));
	}

	@Test
	void nameLengthLimitIs100Characters() {
		assertTrue(InputUtility.isValidName("a".repeat(100)));
		assertFalse(InputUtility.isValidName("a".repeat(101)));
	}

	// --------------------------------------------------------------- emails

	@ParameterizedTest
	@ValueSource(strings = { "amin@email.com", "first.last@mail.co.uk", "user+tag@example.org", "A@b.io" })
	void validEmailsAreAccepted(String email) {
		assertTrue(InputUtility.isValidEmail(email));
	}

	@ParameterizedTest
	@ValueSource(strings = { "plainaddress", "@no-local.com", "a@b", "a@@b.com", "a b@c.com", "a..b@c.com", "user@.com",
			"user@domain.c", "user@-domain.com", "" })
	void invalidEmailsAreRejected(String email) {
		assertFalse(InputUtility.isValidEmail(email));
	}

	@Test
	void nullEmailIsRejected() {
		assertFalse(InputUtility.isValidEmail(null));
	}

	@Test
	void emailIsStoredInLowerCase() {
		assertEquals("amin@email.com", InputUtility.normalizeEmail("  Amin@Email.COM "));
	}

	// --------------------------------------------------------------- phones

	@ParameterizedTest
	@ValueSource(strings = { "1112223333", "111-222-3333", "(111) 222-3333", "+14155552671" })
	void validPhonesAreAccepted(String phone) {
		assertTrue(InputUtility.isValidPhone(phone));
	}

	@ParameterizedTest
	@ValueSource(strings = { "111", "abc1234567", "12345", "+", "1112223333444455", "" })
	void invalidPhonesAreRejected(String phone) {
		assertFalse(InputUtility.isValidPhone(phone));
	}

	@Test
	void phoneIsStoredWithoutSeparators() {
		assertEquals("1112223333", InputUtility.normalizePhone("(111) 222-3333"));
	}

	// -------------------------------------------------------------- amounts

	@ParameterizedTest
	@ValueSource(strings = { "100", "100.5", "0.01", "100.50" })
	void validAmountFormatsAreAccepted(String text) {
		assertTrue(InputUtility.isValidAmountFormat(text));
	}

	@ParameterizedTest
	@ValueSource(strings = { "abc", "-5", "1e3", "1.234", "", ".5", "1,000" })
	void invalidAmountFormatsAreRejected(String text) {
		assertFalse(InputUtility.isValidAmountFormat(text));
	}

	@Test
	void amountMustBeGreaterThanZeroAndFitTheDatabaseColumn() {
		assertTrue(InputUtility.isValidAmount(new BigDecimal("0.01")));
		assertTrue(InputUtility.isValidAmount(new BigDecimal("9999999999.99")));
		assertFalse(InputUtility.isValidAmount(BigDecimal.ZERO));
		assertFalse(InputUtility.isValidAmount(new BigDecimal("-1")));
		assertFalse(InputUtility.isValidAmount(new BigDecimal("10000000000.00")));
		assertFalse(InputUtility.isValidAmount(null));
	}

	// ------------------------------------------------- account type and numbers

	@ParameterizedTest
	@ValueSource(strings = { "Savings", "savings", "CURRENT", "  current " })
	void validAccountTypesAreAccepted(String type) {
		assertTrue(InputUtility.isValidAccountType(type));
	}

	@ParameterizedTest
	@ValueSource(strings = { "Gold", "", "Sav" })
	void invalidAccountTypesAreRejected(String type) {
		assertFalse(InputUtility.isValidAccountType(type));
	}

	@Test
	void accountTypeIsNormalizedToOneSpelling() {
		assertEquals("Savings", InputUtility.normalizeAccountType("SAVINGS"));
		assertEquals("Current", InputUtility.normalizeAccountType(" current "));
		assertThrows(IllegalArgumentException.class, () -> InputUtility.normalizeAccountType("Gold"));
	}

	@Test
	void accountNumbersMustHaveExactly10Digits() {
		assertTrue(InputUtility.isValidAccountNumber(1_000_000_000L));
		assertTrue(InputUtility.isValidAccountNumber(5_378_012_606L));
		assertFalse(InputUtility.isValidAccountNumber(999_999_999L));
		assertFalse(InputUtility.isValidAccountNumber(10_000_000_000L));
		assertFalse(InputUtility.isValidAccountNumber(0));
		assertFalse(InputUtility.isValidAccountNumber(-1));
	}

	@Test
	void customerIdMustBePositive() {
		assertTrue(InputUtility.isValidCustomerId(1));
		assertFalse(InputUtility.isValidCustomerId(0));
		assertFalse(InputUtility.isValidCustomerId(-3));
	}

	@Test
	void transactionTypeFilterIsCaseInsensitive() {
		assertTrue(InputUtility.isValidTransactionType("deposit"));
		assertTrue(InputUtility.isValidTransactionType("TRANSFER"));
		assertFalse(InputUtility.isValidTransactionType("REFUND"));
		assertFalse(InputUtility.isValidTransactionType(null));
	}
}