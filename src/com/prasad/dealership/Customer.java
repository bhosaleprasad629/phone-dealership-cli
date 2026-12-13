package com.prasad.dealership;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a customer capable of browsing phones, topping up wallet funds,
 * and buying outright or via EMI.
 */
public class Customer {
	private final int customerId;
	private final String name;
	private double walletBalance;
	private final int creditScore;
	private final List<Phone> purchasedPhones;
	private final List<String> activeEmis;

	public Customer(int customerId, String name, double walletBalance, int creditScore) {
		this.customerId = customerId;
		this.name = name;
		this.walletBalance = walletBalance;
		this.creditScore = creditScore;
		this.purchasedPhones = new ArrayList<>();
		this.activeEmis = new ArrayList<>();
	}

	public int getCustomerId() {
		return customerId;
	}

	public String getName() {
		return name;
	}

	public double getWalletBalance() {
		return walletBalance;
	}

	public int getCreditScore() {
		return creditScore;
	}

	public void addFunds(double amount) {
		if (amount <= 0) {
			System.out.println("Top-up amount must be greater than zero.");
			return;
		}
		this.walletBalance += amount;
		System.out.printf("[Wallet Top-Up] %s added ₹%,.2f. New Balance: ₹%,.2f%n", name, amount, walletBalance);
	}

	public void deductBalance(double amount) {
		this.walletBalance -= amount;
	}

	public void addPurchasedPhone(Phone phone) {
		this.purchasedPhones.add(phone);
	}

	public void addActiveEmi(String emiDetails) {
		this.activeEmis.add(emiDetails);
	}

	public void browseAffordablePhones(PhoneDealer dealer) {
		System.out.printf("\n--- Affordable In-Stock Phones for %s (Balance: ₹%,.2f) ---%n", name, walletBalance);
		List<Phone> affordable = dealer.getInventory().stream()
				.filter(p -> p.getStock() > 0 && p.getPrice() <= walletBalance).toList();

		if (affordable.isEmpty()) {
			System.out.println("No phones available within your current wallet balance (EMI options available).");
		} else {
			affordable.forEach(System.out::println);
		}
	}

	public void searchByBrand(PhoneDealer dealer, String brand) {
		System.out.println("\n--- " + name + " searching for brand: " + brand + " ---");
		List<Phone> matches = dealer.getInventory().stream().filter(p -> p.getBrand().equalsIgnoreCase(brand.trim()))
				.toList();

		if (matches.isEmpty()) {
			System.out.println("No phones found for brand: " + brand);
		} else {
			matches.forEach(System.out::println);
		}
	}

	public boolean buyPhone(PhoneDealer dealer, int phoneId) {
		System.out.println("\n" + name + " is requesting to buy Phone ID: " + phoneId + " (Full Payment)");
		return dealer.sellPhone(this, phoneId);
	}

	public boolean buyPhoneOnEmi(PhoneDealer dealer, int phoneId, int tenureMonths) {
		System.out.println(
				"\n" + name + " is requesting to buy Phone ID: " + phoneId + " on " + tenureMonths + "-month EMI");
		return dealer.sellPhone(this, phoneId, true, tenureMonths);
	}

	public void viewMyPurchases() {
		System.out.printf("\n--- %s's Account Summary (Cust ID: %d | Remaining Balance: ₹%,.2f) ---%n", name,
				customerId, walletBalance);
		System.out.println("Owned Phones:");
		if (purchasedPhones.isEmpty()) {
			System.out.println("  None");
		} else {
			purchasedPhones.forEach(
					p -> System.out.println("  - " + p.getBrand() + " " + p.getModel() + " (" + p.getSpecs() + ")"));
		}

		if (!activeEmis.isEmpty()) {
			System.out.println("Active EMI Plans:");
			activeEmis.forEach(emi -> System.out.println("  - " + emi));
		}
	}

	@Override
	public String toString() {
		return String.format(
				"Customer [Cust ID: %d | Name: %s | Wallet Balance: ₹%,.2f | Credit Score: %d | Phones Owned: %d]",
				customerId, name, walletBalance, creditScore, purchasedPhones.size());
	}
}
