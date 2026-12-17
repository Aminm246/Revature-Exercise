package com.banking.utility;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// Console input helpers AND the rules for what counts as valid input.
// The read...() methods keep asking until the user types a valid value (validation rule 11).
// The is...() and normalize...() methods hold the rules, so BankingOperations can reuse them as a safety net.
// The logger records WHAT kind of input was bad, but never the text itself (it could be an email or phone).
public class InputUtility {

	private static final Logger logger = LoggerFactory.getLogger(InputUtility.class);

	// One shared Scanner for the whole program. Several Scanners on System.in cause
	// bugs.
	private static final Scanner scanner = new Scanner(System.in);

	// A regex (regular expression) describes the allowed shape of a piece of text.
	// Name: starts with a letter, then letters, spaces, periods, apostrophes or
	// hyphens. 2 to 100 characters.
	private static final Pattern NAME_PATTERN = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,99}$");

	// Email: name part, one @, then a domain such as mail.co.uk. No double dots, no
	// spaces.
	private static final Pattern EMAIL_PATTERN = Pattern
			.compile("^[A-Za-z0-9]+([._%+-][A-Za-z0-9]+)*@([A-Za-z0-9]+(-[A-Za-z0-9]+)*\\.)+[A-Za-z]{2,}$");

	// Phone: optional + then 10 to 14 digits (at most 15 characters, the size of
	// the database column).
	private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,14}$");

	// Amount: digits with an optional decimal part of 1 or 2 digits. This blocks
	// "-5", "1e3" and "1.234".
	private static final Pattern AMOUNT_PATTERN = Pattern.compile("^[0-9]+(\\.[0-9]{1,2})?$");

	// DECIMAL(12,2) can hold at most 10 digits before the decimal point.
	private static final BigDecimal MAX_AMOUNT = new BigDecimal("9999999999.99");

	// Collections: a Set is ideal for "is this value allowed?" checks.
	private static final Set<String> ACCOUNT_TYPES = Set.of("savings", "current");
	private static final Set<String> TRANSACTION_TYPES = Set.of("DEPOSIT", "WITHDRAWAL", "TRANSFER");

	private InputUtility() {
	} // only static methods, so nobody creates an object

	// ------------------------------------------------------------ VALIDATION RULES

	public static boolean isValidName(String name) {
		// Every check starts with a null test, because calling a method on null would
		// crash.
		return name != null && NAME_PATTERN.matcher(name.trim()).matches();
	}

	public static boolean isValidEmail(String email) {
		if (email == null) {
			return false;
		}
		String trimmed = email.trim();
		// Length is checked because the database column holds at most 100 characters.
		return trimmed.length() <= 100 && EMAIL_PATTERN.matcher(trimmed).matches();
	}

	// Emails are stored in lower case so "Ann@Mail.com" and "ann@mail.com" are the
	// same customer.
	// Locale.ROOT avoids odd results on computers set to languages like Turkish.
	public static String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	// Removes spaces, brackets, dots and dashes, so "(111) 222-3333" becomes
	// "1112223333".
	public static String normalizePhone(String phone) {
		return phone == null ? "" : phone.replaceAll("[\\s().-]", "");
	}

	public static boolean isValidPhone(String phone) {
		return PHONE_PATTERN.matcher(normalizePhone(phone)).matches();
	}

	// Checks the TEXT of an amount before it is converted to a number.
	public static boolean isValidAmountFormat(String text) {
		return text != null && AMOUNT_PATTERN.matcher(text.trim()).matches();
	}

	// Checks the NUMBER: greater than zero and small enough for the database
	// column.
	public static boolean isValidAmount(BigDecimal amount) {
		return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && amount.compareTo(MAX_AMOUNT) <= 0;
	}

	public static boolean isValidAccountType(String type) {
		return type != null && ACCOUNT_TYPES.contains(type.trim().toLowerCase(Locale.ROOT));
	}

	// Turns "savings" or "SAVINGS" into "Savings" (and the same for Current).
	public static String normalizeAccountType(String type) {
		if (!isValidAccountType(type)) {
			throw new IllegalArgumentException("Account type must be Savings or Current.");
		}
		return type.trim().toLowerCase(Locale.ROOT).equals("savings") ? "Savings" : "Current";
	}

	// Generated account numbers are always 10 digits.
	public static boolean isValidAccountNumber(long accountNumber) {
		return accountNumber >= 1_000_000_000L && accountNumber <= 9_999_999_999L;
	}

	public static boolean isValidCustomerId(int customerId) {
		return customerId > 0;
	}

	public static boolean isValidTransactionType(String type) {
		return type != null && TRANSACTION_TYPES.contains(type.trim().toUpperCase(Locale.ROOT));
	}

	// ------------------------------------------------------------ CONSOLE READERS

	// Reads a line of text. nextLine() is used everywhere so leftover newlines
	// never cause trouble.
	public static String readString(String prompt) {
		System.out.print(prompt);
		return scanner.nextLine().trim();
	}

	// Reads a whole number (used for the menu choice).
	public static int readInt(String prompt) {
		while (true) {
			String text = readString(prompt);
			try {
				return Integer.parseInt(text);
			} catch (NumberFormatException e) {
				logger.warn("Invalid whole number entered");
				System.out.println("Please enter a valid whole number.");
			}
		}
	}

	// Reads a long number (account numbers are too big for int).
	public static long readLong(String prompt) {
		while (true) {
			String text = readString(prompt);
			try {
				return Long.parseLong(text);
			} catch (NumberFormatException e) {
				logger.warn("Invalid long number entered");
				System.out.println("Please enter a valid number.");
			}
		}
	}

	// Customer name, for example "Amin Mohamed" or "Mary-Jane O'Neil".
	public static String readName(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (isValidName(text)) {
				return text;
			}
			logger.warn("Invalid name format entered");
			System.out.println(
					"Invalid name. Use 2 to 100 letters. Spaces, apostrophes, hyphens and periods are allowed.");
		}
	}

	// Email, for example "amin@email.com". Returned in lower case.
	public static String readEmail(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (isValidEmail(text)) {
				return normalizeEmail(text);
			}
			logger.warn("Invalid email format entered");
			System.out.println("Invalid email. Use the format name@domain.com (max 100 characters).");
		}
	}

	// Phone, for example "111-222-3333" or "+14155552671". Returned with only
	// digits (and a leading +).
	public static String readPhone(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (isValidPhone(text)) {
				return normalizePhone(text);
			}
			logger.warn("Invalid phone format entered");
			System.out.println(
					"Invalid phone. Enter 10 to 14 digits, with an optional leading + (dashes and spaces are fine).");
		}
	}

	public static int readCustomerId(String prompt) {
		while (true) {
			int id = readInt(prompt);
			if (isValidCustomerId(id)) {
				return id;
			}
			System.out.println("Customer ID must be a positive number.");
		}
	}

	public static long readAccountNumber(String prompt) {
		while (true) {
			long number = readLong(prompt);
			if (isValidAccountNumber(number)) {
				return number;
			}
			logger.warn("Account number with the wrong length entered");
			System.out.println("Account numbers have exactly 10 digits.");
		}
	}

	// Money as BigDecimal (never double, to avoid rounding errors).
	public static BigDecimal readAmount(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (!isValidAmountFormat(text)) {
				logger.warn("Invalid amount format entered");
				System.out.println("Enter a positive amount with at most 2 decimal places, for example 100.50");
				continue; // skip the rest of this loop pass and ask again
			}
			BigDecimal amount = new BigDecimal(text.trim());
			if (isValidAmount(amount)) {
				return amount;
			}
			System.out.println("Amount must be greater than zero and no more than 9,999,999,999.99");
		}
	}

	// Reads the opening deposit for a new account. Unlike readAmount, zero is
	// allowed when the
	// minimum is zero (a Current account). A Savings account passes its own minimum
	// ($5.00).
	public static BigDecimal readOpeningDeposit(String prompt, BigDecimal minimum) {
		while (true) {
			String text = readString(prompt);
			if (!isValidAmountFormat(text)) {
				logger.warn("Invalid opening deposit format entered");
				// The format check also rejects negative numbers and letters, so the message
				// names them.
				System.out.println("Enter an amount of 0 or more with at most 2 decimal places, "
						+ "for example 5.00 (no negative numbers or letters).");
				continue; // skip the rest of this loop pass and ask again
			}
			BigDecimal amount = new BigDecimal(text.trim());
			// compareTo is negative when amount is smaller than the minimum.
			if (amount.compareTo(minimum) < 0) {
				System.out.println("The opening deposit must be at least $" + minimum);
				continue;
			}
			if (amount.compareTo(MAX_AMOUNT) > 0) {
				System.out.println("Amount must be no more than 9,999,999,999.99");
				continue;
			}
			return amount;
		}
	}

	// Returns "Savings" or "Current".
	public static String readAccountType(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (isValidAccountType(text)) {
				return normalizeAccountType(text);
			}
			logger.warn("Invalid account type entered");
			System.out.println("Account type must be Savings or Current.");
		}
	}

	// Returns a valid transaction type in upper case, or "" when the user just
	// presses Enter (meaning "all").
	public static String readTransactionFilter(String prompt) {
		while (true) {
			String text = readString(prompt);
			if (text.isEmpty()) {
				return "";
			}
			if (isValidTransactionType(text)) {
				return text.toUpperCase(Locale.ROOT);
			}
			System.out.println("Type DEPOSIT, WITHDRAWAL or TRANSFER, or press Enter to see everything.");
		}
	}

	// Returns true for y/yes and false for n/no.
	public static boolean readYesNo(String prompt) {
		while (true) {
			String text = readString(prompt).toLowerCase(Locale.ROOT);
			if (text.equals("y") || text.equals("yes")) {
				return true;
			}
			if (text.equals("n") || text.equals("no")) {
				return false;
			}
			System.out.println("Please answer y or n.");
		}
	}
}