package com.banking;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

// Entry point. Shows the menu, reads VALIDATED input and calls BankingOperations.
// BankingOperations already logs every success and failure, so here we only show friendly messages.
public class Main {

	private static final Logger logger = LoggerFactory.getLogger(Main.class);

	public static void main(String[] args) {
		logger.info("Banking application started");

		// The variable type is the interface, the object is the implementation.
		BankOperations bank = new BankingOperations();
		boolean running = true;

		while (running) {
			printMenu();
			int choice = InputUtility.readInt("Enter your choice: ");

			// One try/catch around the whole switch means one failed action never ends the
			// program.
			try {
				switch (choice) {
				case 1:
					String name = InputUtility.readName("Customer name: ");
					String email = InputUtility.readEmail("Email: ");
					String phone = InputUtility.readPhone("Phone (10-14 digits): ");
					Customer created = bank.createCustomer(name, email, phone);
					System.out.println("Customer created. Your customer ID is " + created.getCustomerId());
					break;

				case 2:
					int customerId = InputUtility.readCustomerId("Customer ID: ");
					String accountType = InputUtility.readAccountType("Account type (Savings/Current): ");

					// A Savings account must open with at least the savings minimum ($5.00).
					// A Current account can open with 0.
					BigDecimal openingDeposit;
					if (accountType.equals("Savings")) {
						openingDeposit = InputUtility.readOpeningDeposit(
								"Opening deposit (minimum $" + SavingsAccount.MINIMUM_BALANCE + "): ",
								SavingsAccount.MINIMUM_BALANCE);
					} else {
						openingDeposit = InputUtility.readOpeningDeposit("Opening deposit (0 or more): ",
								BigDecimal.ZERO);
					}

					Account account = bank.createAccount(customerId, accountType, openingDeposit);
					System.out.println("Account created. Account number: " + account.getAccountNumber());
					break;

				case 3:
					int id = InputUtility.readCustomerId("Customer ID: ");
					System.out.println(bank.getCustomer(id));
					break;

				case 4:
					long depAcc = InputUtility.readAccountNumber("Account number: ");
					BigDecimal depAmt = InputUtility.readAmount("Deposit amount: ");
					bank.deposit(depAcc, depAmt);
					System.out.println("Deposit successful.");
					break;

				case 5:
					long wdAcc = InputUtility.readAccountNumber("Account number: ");
					BigDecimal wdAmt = InputUtility.readAmount("Withdrawal amount: ");
					bank.withdraw(wdAcc, wdAmt);
					System.out.println("Withdrawal successful.");
					break;

				case 6:
					// Prints the full account details, which includes the current balance.
					long balAcc = InputUtility.readAccountNumber("Account number: ");
					System.out.println(bank.getAccount(balAcc));
					break;

				case 7:
					long from = InputUtility.readAccountNumber("Sender account number: ");
					long to = InputUtility.readAccountNumber("Receiver account number: ");
					BigDecimal amount = InputUtility.readAmount("Transfer amount: ");
					bank.transfer(from, to, amount);
					System.out.println("Transfer successful.");
					break;

				case 8:
					long histAcc = InputUtility.readAccountNumber("Account number: ");
					showHistory(bank, histAcc);
					break;

				case 9:
					running = false;
					System.out.println("Thank you for using the Banking Management System.");
					break;

				default:
					// Validation rule 11: a wrong menu number shows a message and loops again.
					logger.warn("Invalid menu choice entered: {}", choice);
					System.out.println("Invalid choice. Please enter a number from 1 to 9.");
				}

			} catch (InvalidAccountException | InsufficientBalanceException | IllegalArgumentException e) {
				// Expected business problems: show the message to the user.
				System.out.println("Error: " + e.getMessage());
			} catch (SQLException e) {
				// Already logged in detail by BankingOperations. The user gets a short message.
				System.out.println("A database error occurred. Please try again or contact support.");
			}
		}
		logger.info("Banking application closed");
	}

	// Shows the history (optionally filtered) and a summary calculated with
	// streams.
	private static void showHistory(BankOperations bank, long accountNumber)
			throws InvalidAccountException, SQLException {
		List<Transaction> history = bank.getTransactionHistory(accountNumber);
		if (history.isEmpty()) {
			System.out.println("No transactions found for this account.");
			return;
		}

		// An empty filter means "show everything". Otherwise the lambda in filterByType
		// keeps matching rows.
		String filter = InputUtility
				.readTransactionFilter("Filter by type (DEPOSIT / WITHDRAWAL / TRANSFER) or press Enter for all: ");
		List<Transaction> shown = filter.isEmpty() ? history : bank.filterByType(history, filter);

		if (shown.isEmpty()) {
			System.out.println("No " + filter + " transactions found for this account.");
			return;
		}
		shown.forEach(System.out::println); // method reference: prints each transaction

		System.out.println("---- Summary by type ----");
		Map<String, BigDecimal> summary = bank.summarizeByType(shown);
		summary.forEach((txType, total) -> System.out.println(txType + ": " + total)); // lambda
	}

	private static void printMenu() {
		System.out.println("\n====================================");
		System.out.println("       BANKING MANAGEMENT SYSTEM");
		System.out.println("====================================\n");
		System.out.println("1. Create Customer");
		System.out.println("2. Create Bank Account");
		System.out.println("3. View Customer Details");
		System.out.println("4. Deposit Money");
		System.out.println("5. Withdraw Money");
		System.out.println("6. Check Account Balance");
		System.out.println("7. Transfer Money");
		System.out.println("8. View Transaction History");
		System.out.println("9. Exit\n");
	}
}