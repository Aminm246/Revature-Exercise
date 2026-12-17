package com.banking.model;

// Represents one row of the customers table. It only holds data, with no banking logic.
public class Customer {
	private int customerId;
	private String customerName;
	private String email;
	private String phone;

	// Used when creating a NEW customer. There is no ID yet because MySQL generates it.
	public Customer(String customerName, String email, String phone) {
		this.customerName = customerName;
		this.email = email;
		this.phone = phone;
	}

	// Used when loading an EXISTING customer from the database (it already has an ID).
	public Customer(int customerId, String customerName, String email, String phone) {
		this.customerId = customerId;
		this.customerName = customerName;
		this.email = email;
		this.phone = phone;
	}

	// Controls how a Customer looks when printed with System.out.println.
	@Override
	public String toString() {
		return "Customer Id: " + customerId + "\n" +
				"Customer Name: " + customerName + "\n" +
				"Email: " + email + "\n" +
				"Phone: " + phone;
	}

	public int getCustomerId() { return customerId; }
	public void setCustomerId(int customerId) { this.customerId = customerId; }

	public String getCustomerName() { return customerName; }
	public void setCustomerName(String customerName) { this.customerName = customerName; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
}