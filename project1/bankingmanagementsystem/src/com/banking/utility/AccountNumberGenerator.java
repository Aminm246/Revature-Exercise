package com.banking.utility;

import java.util.concurrent.ThreadLocalRandom;

// Generates random 10-digit account numbers. Numbers can repeat, so BankingOperations
// checks the database and asks for another one if the number is already taken.
public class AccountNumberGenerator {

	private AccountNumberGenerator() { } // only static methods, so nobody creates an object

	public static long generate() {
		// The second number is exclusive: this gives 1000000000 to 9999999999 (always 10 digits).
		return ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
	}
}