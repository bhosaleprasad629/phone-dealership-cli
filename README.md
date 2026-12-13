# Phone Dealership & EMI System (CLI)

A console-based Phone Dealership and Showroom Inventory Management System built purely with **Core Java 21+** (OOP, Collections, Java Streams, and Lambdas).

## Key Features
* **Shared Showroom Inventory:** Multiple dealers operate on a single centralized inventory list with real-time stock updates.
* **Role-Based Operations:** Separate `PhoneDealer` (add/restock phones, update prices, process sales, track revenue) and `Customer` (browse affordable phones, search by brand, window-shop, top up wallet) models.
* **Dual Payment Modes (Full Payment & EMI):** Supports instant full payment or credit-score-validated (`>= 700`) EMI financing (`20%` down payment, `0%` No-Cost EMI for `3`/`6` months, `12% p.a.` reducing-balance interest for `9`/`12` months)—even when the customer has sufficient wallet balance.

## Project Structure
```text
src/com/prasad/dealership/
├── Phone.java                 # Smartphone model (specs, price, stock)
├── PhoneDealer.java           # Seller role, shared inventory & EMI engine
├── Customer.java              # Buyer role, stream filtering & wallet/EMI tracker
└── PhoneDealershipImpl.java   # Interactive menu-driven CLI entry point
```

## How to Run
```bash
git clone https://github.com
cd phone-dealership-cli
javac -d bin src/com/prasad/dealership/*.java
java -cp bin com.prasad.dealership.PhoneDealershipImpl
```
