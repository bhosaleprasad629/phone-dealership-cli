package com.prasad.dealership;

/**
 * Domain model representing a smartphone's specifications, pricing, and
 * showroom stock.
 */
public class Phone {
	private final int id;
	private final String brand;
	private final String model;
	private final String specs;
	private double price;
	private int stock;

	public Phone(int id, String brand, String model, String specs, double price, int stock) {
		this.id = id;
		this.brand = brand;
		this.model = model;
		this.specs = specs;
		this.price = price;
		this.stock = stock;
	}

	public int getId() {
		return id;
	}

	public String getBrand() {
		return brand;
	}

	public String getModel() {
		return model;
	}

	public String getSpecs() {
		return specs;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getStock() {
		return stock;
	}

	public void setStock(int stock) {
		this.stock = stock;
	}

	@Override
	public String toString() {
		return String.format("ID: %d | %-8s %-16s | %-15s | ₹%,.2f | Stock: %d", id, brand, model, specs, price, stock);
	}
}
