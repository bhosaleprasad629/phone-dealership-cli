package com.prasad.dealership;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Represents a dealership employee/seller operating on a shared showroom
 * inventory.
 */
public class PhoneDealer {
	private final int employeeId;
	private final String name;
	private final List<Phone> inventory;
	private int totalSalesCount;
	private double totalRevenueCollected;

	public PhoneDealer(int employeeId, String name, List<Phone> showroomInventory) {
		this.employeeId = employeeId;
		this.name = name;
		this.inventory = showroomInventory;
	}

	public int getEmployeeId() {
		return employeeId;
	}

	public String getName() {
		return name;
	}

	/**
	 * Return unmodifiable view so external callers cannot mutate stock without
	 * dealer validation
	 */
	public List<Phone> getInventory() {
		return Collections.unmodifiableList(inventory);
	}

	private Optional<Phone> findPhoneById(int phoneId) {
		return inventory.stream().filter(p -> p.getId() == phoneId).findFirst();
	}

	public void addPhoneToInventory(Phone phone) {
		if (findPhoneById(phone.getId()).isPresent()) {
			System.out.println("Failed: Phone ID " + phone.getId() + " already exists in showroom.");
			return;
		}
		if (phone.getPrice() <= 0 || phone.getStock() < 0) {
			System.out.println("Failed: Price must be positive and stock cannot be negative.");
			return;
		}
		inventory.add(phone);
		System.out.println("[PhoneDealer " + name + "] Added: " + phone.getBrand() + " " + phone.getModel());
	}

	public void restockPhone(int phoneId, int additionalUnits) {
		if (additionalUnits <= 0) {
			System.out.println("Restock units must be greater than zero.");
			return;
		}
		findPhoneById(phoneId).ifPresentOrElse(p -> {
			p.setStock(p.getStock() + additionalUnits);
			System.out.println("[PhoneDealer " + name + "] Restocked " + p.getModel() + " (+" + additionalUnits
					+ "). New Stock: " + p.getStock());
		}, () -> System.out.println("Phone ID " + phoneId + " not found."));
	}

	public void updatePrice(int phoneId, double newPrice) {
		if (newPrice <= 0) {
			System.out.println("Price must be greater than zero.");
			return;
		}
		findPhoneById(phoneId).ifPresentOrElse(p -> {
			p.setPrice(newPrice);
			System.out.printf("[PhoneDealer %s] Updated %s price to ₹%,.2f%n", name, p.getModel(), newPrice);
		}, () -> System.out.println("Phone ID " + phoneId + " not found."));
	}

	public boolean sellPhone(Customer customer, int phoneId) {
		return sellPhone(customer, phoneId, false, 0);
	}

	/**
	 * Processes a phone sale via full payment or EMI (allowed even if wallet
	 * balance is sufficient).
	 */
	public boolean sellPhone(Customer customer, int phoneId, boolean optForEmi, int tenureMonths) {
		Phone phone = findPhoneById(phoneId).orElse(null);

		if (phone == null) {
			System.out.println("Sale Failed: Phone ID " + phoneId + " does not exist.");
			return false;
		}
		if (phone.getStock() <= 0) {
			System.out.println("Sale Failed: " + phone.getModel() + " is out of stock.");
			return false;
		}

		if (optForEmi) {
			return processEmiSale(customer, phone, tenureMonths);
		}

		if (customer.getWalletBalance() < phone.getPrice()) {
			double sampleEmi = calculateMonthlyEmi(phone.getPrice() * 0.80, 12.0, 12);
			System.out.printf(
					"Insufficient Balance for %s (Short by ₹%,.2f). EMI Option: 20%% down payment + ₹%,.2f/month for 12 months.%n",
					phone.getModel(), (phone.getPrice() - customer.getWalletBalance()), sampleEmi);
			return false;
		}

		phone.setStock(phone.getStock() - 1);
		customer.deductBalance(phone.getPrice());
		customer.addPurchasedPhone(phone);
		totalSalesCount++;
		totalRevenueCollected += phone.getPrice();

		System.out.printf("[SOLD - FULL PAYMENT] %s (Emp#%d) sold %s %s to %s (Cust#%d) for ₹%,.2f%n", name, employeeId,
				phone.getBrand(), phone.getModel(), customer.getName(), customer.getCustomerId(), phone.getPrice());
		return true;
	}

	/**
	 * Validates tenure, credit score (>= 700), and 20% down payment before
	 * approving EMI
	 */
	private boolean processEmiSale(Customer customer, Phone phone, int tenureMonths) {
		if (tenureMonths != 3 && tenureMonths != 6 && tenureMonths != 9 && tenureMonths != 12) {
			System.out.println("EMI Rejected: Invalid tenure. Please choose 3, 6, 9, or 12 months.");
			return false;
		}
		if (customer.getCreditScore() < 700) {
			System.out.println("EMI Rejected: Credit score (" + customer.getCreditScore() + ") is below minimum 700.");
			return false;
		}

		double downPayment = phone.getPrice() * 0.20;
		if (customer.getWalletBalance() < downPayment) {
			System.out.printf(
					"EMI Rejected: Insufficient balance for 20%% down payment (Required: ₹%,.2f, Available: ₹%,.2f).%n",
					downPayment, customer.getWalletBalance());
			return false;
		}

		double loanPrincipal = phone.getPrice() - downPayment;
		double annualInterestRate = (tenureMonths <= 6) ? 0.0 : 12.0; // 0% No-Cost EMI up to 6 months
		double monthlyEmi = calculateMonthlyEmi(loanPrincipal, annualInterestRate, tenureMonths);

		phone.setStock(phone.getStock() - 1);
		customer.deductBalance(downPayment);
		customer.addPurchasedPhone(phone);
		totalSalesCount++;
		totalRevenueCollected += downPayment;

		String emiSummary = String.format("%s %s | Down Payment: ₹%,.2f | ₹%,.2f/month x %d mos (%.0f%% p.a.)",
				phone.getBrand(), phone.getModel(), downPayment, monthlyEmi, tenureMonths, annualInterestRate);
		customer.addActiveEmi(emiSummary);

		System.out.printf(
				"[SOLD - EMI APPROVED] %s (Emp#%d) sold %s %s to %s (Cust#%d) | Down Payment: ₹%,.2f | Monthly EMI: ₹%,.2f (%d mos @ %.0f%% p.a.)%n",
				name, employeeId, phone.getBrand(), phone.getModel(), customer.getName(), customer.getCustomerId(),
				downPayment, monthlyEmi, tenureMonths, annualInterestRate);
		return true;
	}

	/**
	 * Standard reducing-balance EMI formula: P * r * (1+r)^n / ((1+r)^n - 1)
	 */
	private double calculateMonthlyEmi(double principal, double annualRate, int months) {
		if (annualRate == 0) {
			return principal / months;
		}
		double monthlyRate = (annualRate / 12) / 100;
		double factor = Math.pow(1 + monthlyRate, months);
		return (principal * monthlyRate * factor) / (factor - 1);
	}

	public void viewInventory() {
		System.out.println("\n--- Showroom Inventory (Accessed by " + name + " | Emp ID: " + employeeId + ") ---");
		if (inventory.isEmpty()) {
			System.out.println("No phones currently in showroom.");
		} else {
			inventory.forEach(System.out::println);
		}
	}

	@Override
	public String toString() {
		return String.format("PhoneDealer [Emp ID: %d | Name: %s | Phones Sold: %d | Cash Collected: ₹%,.2f]",
				employeeId, name, totalSalesCount, totalRevenueCollected);
	}
}
