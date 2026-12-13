package com.prasad.dealership;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Interactive console entry point coordinating multi-dealer showroom operations
 * and customer workflows.
 */
public class PhoneDealershipImpl {

	public static void main(String[] args) {
		List<Phone> showroomInventory = new ArrayList<>();
		Map<Integer, PhoneDealer> dealers = new LinkedHashMap<>();
		Map<Integer, Customer> customers = new LinkedHashMap<>();

		// Dealers sharing the same central showroom inventory
		PhoneDealer d1 = new PhoneDealer(101, "Rohan", showroomInventory);
		PhoneDealer d2 = new PhoneDealer(102, "Sneha", showroomInventory);

		d1.addPhoneToInventory(new Phone(1, "Apple", "iPhone 16", "8GB / 128GB", 79900, 3));
		d1.addPhoneToInventory(new Phone(2, "Samsung", "Galaxy S24", "8GB / 256GB", 74999, 2));
		d2.addPhoneToInventory(new Phone(3, "OnePlus", "OnePlus 13R", "12GB / 256GB", 42999, 5));
		d2.addPhoneToInventory(new Phone(4, "Google", "Pixel 9", "8GB / 128GB", 79999, 4));

		dealers.put(d1.getEmployeeId(), d1);
		dealers.put(d2.getEmployeeId(), d2);

		// Customers with varied wallet balances and credit scores
		Customer c1 = new Customer(501, "Prasad", 90000, 760);
		Customer c2 = new Customer(502, "Amit", 35000, 680);

		customers.put(c1.getCustomerId(), c1);
		customers.put(c2.getCustomerId(), c2);

		try (Scanner sc = new Scanner(System.in)) {
			boolean running = true;

			while (running) {
				try {
					System.out.println("\n=== SHARED SHOWROOM PHONE DEALERSHIP MENU ===");
					System.out.println("1. View Central Showroom Inventory");
					System.out.println("2. View All Registered Dealers & Customers");
					System.out.println("3. Register New Dealer");
					System.out.println("4. Register New Customer");
					System.out.println("5. Dealer Actions (Add / Restock / Update Price)");
					System.out.println("6. Customer Portal (Browse / Search / Buy / Exit Without Buying)");
					System.out.println("7. Customer Account & EMI Summary");
					System.out.println("8. Exit");
					System.out.print("Choose action: ");

					int choice = sc.nextInt();
					sc.nextLine();

					switch (choice) {
					case 1 -> {
						System.out.println("\n--- Central Showroom Inventory ---");
						showroomInventory.forEach(System.out::println);
					}

					case 2 -> {
						System.out.println("\n--- Registered Dealers ---");
						dealers.values().forEach(System.out::println);
						System.out.println("\n--- Registered Customers ---");
						customers.values().forEach(System.out::println);
					}

					case 3 -> {
						System.out.print("Enter New Employee ID: ");
						int empId = sc.nextInt();
						sc.nextLine();
						if (dealers.containsKey(empId)) {
							System.out.println("Dealer ID already exists!");
							break;
						}
						System.out.print("Enter Dealer Name: ");
						String name = sc.nextLine();
						dealers.put(empId, new PhoneDealer(empId, name, showroomInventory));
						System.out.println("Registered new dealer: " + name);
					}

					case 4 -> {
						System.out.print("Enter New Customer ID: ");
						int custId = sc.nextInt();
						sc.nextLine();
						if (customers.containsKey(custId)) {
							System.out.println("Customer ID already exists!");
							break;
						}
						System.out.print("Enter Customer Name: ");
						String name = sc.nextLine();
						System.out.print("Enter Initial Wallet Balance: ");
						double balance = sc.nextDouble();
						System.out.print("Enter Credit Score (300-900): ");
						int score = sc.nextInt();
						customers.put(custId, new Customer(custId, name, balance, score));
						System.out.println("Registered new customer: " + name);
					}

					case 5 -> {
						PhoneDealer activeDealer = selectDealer(sc, dealers);
						if (activeDealer == null)
							break;

						activeDealer.viewInventory();
						System.out.println("1. Add New Phone | 2. Restock Phone | 3. Update Price | 4. Back");
						int subChoice = sc.nextInt();
						sc.nextLine();

						if (subChoice == 1) {
							System.out.print("Phone ID: ");
							int id = sc.nextInt();
							sc.nextLine();
							System.out.print("Brand: ");
							String brand = sc.nextLine();
							System.out.print("Model: ");
							String model = sc.nextLine();
							System.out.print("Specs: ");
							String specs = sc.nextLine();
							System.out.print("Price: ");
							double price = sc.nextDouble();
							System.out.print("Stock: ");
							int stock = sc.nextInt();
							activeDealer.addPhoneToInventory(new Phone(id, brand, model, specs, price, stock));
						} else if (subChoice == 2) {
							System.out.print("Phone ID to restock: ");
							int phoneId = sc.nextInt();
							System.out.print("Units to add: ");
							int units = sc.nextInt();
							activeDealer.restockPhone(phoneId, units);
						} else if (subChoice == 3) {
							System.out.print("Phone ID to update price: ");
							int phoneId = sc.nextInt();
							System.out.print("New Price: ");
							double newPrice = sc.nextDouble();
							activeDealer.updatePrice(phoneId, newPrice);
						}
					}

					case 6 -> {
						Customer activeCustomer = selectCustomer(sc, customers);
						PhoneDealer activeDealer = selectDealer(sc, dealers);
						if (activeCustomer == null || activeDealer == null)
							break;

						boolean browsing = true;
						while (browsing) {
							System.out.println("\n--- Customer Portal (" + activeCustomer.getName()
									+ " | Assisted by Dealer: " + activeDealer.getName() + ") ---");
							System.out.println("1. View All Showroom Phones");
							System.out.println("2. Browse Affordable Phones (Within Budget)");
							System.out.println("3. Search Phones by Brand");
							System.out.println("4. Buy a Phone");
							System.out.println("5. Add Wallet Funds");
							System.out.println("6. Done Browsing (Exit Without Buying / Return to Main Menu)");
							System.out.print("Choose customer action: ");

							int custChoice = sc.nextInt();
							sc.nextLine();

							switch (custChoice) {
							case 1 -> activeDealer.viewInventory();

							case 2 -> activeCustomer.browseAffordablePhones(activeDealer);

							case 3 -> {
								System.out.print("Enter Brand name to search: ");
								String brand = sc.nextLine();
								activeCustomer.searchByBrand(activeDealer, brand);
							}

							case 4 -> {
								activeDealer.viewInventory();
								System.out.print("Enter Phone ID to buy (or 0 to cancel): ");
								int phoneId = sc.nextInt();
								if (phoneId == 0) {
									System.out.println(activeCustomer.getName() + " decided not to buy right now.");
									break;
								}

								System.out.print("Choose Payment Mode (1. Full Payment | 2. EMI): ");
								int payMode = sc.nextInt();

								if (payMode == 2) {
									System.out.print("Enter EMI tenure in months (3, 6, 9, 12): ");
									int months = sc.nextInt();
									activeCustomer.buyPhoneOnEmi(activeDealer, phoneId, months);
								} else {
									boolean sold = activeCustomer.buyPhone(activeDealer, phoneId);
									if (!sold) {
										System.out.print("Would you like to switch to EMI instead? (yes/no): ");
										String reply = sc.next().trim();
										if (reply.equalsIgnoreCase("yes")) {
											System.out.print("Enter EMI tenure in months (3, 6, 9, 12): ");
											int months = sc.nextInt();
											activeCustomer.buyPhoneOnEmi(activeDealer, phoneId, months);
										}
									}
								}
							}
							case 5 -> {
								System.out.print("Enter amount to add to wallet: ");
								double amount = sc.nextDouble();
								activeCustomer.addFunds(amount);
							}
							case 6 -> {
								browsing = false;
								System.out.println(activeCustomer.getName()
										+ " finished browsing and exited without further purchase.");
							}
							default -> System.out.println("Invalid option. Choose 1-6.");
							}
						}
					}
					case 7 -> {
						Customer activeCustomer = selectCustomer(sc, customers);
						if (activeCustomer != null) {
							activeCustomer.viewMyPurchases();
						}
					}
					case 8 -> {
						running = false;
						System.out.println("Exiting Dealership System!");
					}
					default -> System.out.println("Invalid option. Choose 1-8.");
					}
				} catch (InputMismatchException e) {
					System.out.println("Invalid input! Please enter numeric values.");
					sc.nextLine();
				}
			}
		}
	}

	private static PhoneDealer selectDealer(Scanner sc, Map<Integer, PhoneDealer> dealers) {
		System.out.println("Available Dealers: " + dealers.keySet());
		System.out.print("Enter Dealer Employee ID: ");
		int id = sc.nextInt();
		PhoneDealer dealer = dealers.get(id);
		if (dealer == null)
			System.out.println("Dealer ID " + id + " not found.");
		return dealer;
	}

	private static Customer selectCustomer(Scanner sc, Map<Integer, Customer> customers) {
		System.out.println("Available Customers: " + customers.keySet());
		System.out.print("Enter Customer ID: ");
		int id = sc.nextInt();
		Customer customer = customers.get(id);
		if (customer == null)
			System.out.println("Customer ID " + id + " not found.");
		return customer;
	}
}