# Inventory Management System (Java)

This is a simple inventory management system created as part of a **Programming II (OOP)** university course.

It allows users to manage:
- **Products** (ID, Name, Quantity, Cost Price)
- **Accounts** (Name, ID, Phone Number, Position)

All data is stored in two CSV files: `products.csv` and `accounts.csv`.  
If the files do not exist, the program will automatically create them.

### Features
- Add, delete, and save products and accounts
- Automatically saves data into CSV files
- Simple GUI built with Java Swing
- Fully self-contained (no external libraries needed)

### How to Run
1. Make sure you have **Java** installed.
2. Download the `.java` file.
3. Open a terminal in the same folder and run:
   ```bash
   javac InventoryManagementSystem.java
   java InventoryManagementSystem
