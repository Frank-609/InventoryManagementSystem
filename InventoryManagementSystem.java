import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class InventoryManagementSystem extends JFrame {

    private JTable productTable;
    private JTable accountTable;
    private DefaultTableModel productTableModel;
    private DefaultTableModel accountTableModel;
    private List<Product> products = new ArrayList<>();
    private List<Account> accounts = new ArrayList<>();

    public InventoryManagementSystem() {
        setLayout(new BorderLayout());

        // Tabbed Pane with Custom Background Color
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(0x01393E)); // same color as the teal (googlr chrome)

        // Create Product Panel
        JPanel productPanel = createProductPanel();
        tabbedPane.addTab("Products", productPanel);

        // Create Account Panel
        JPanel accountPanel = createAccountPanel();
        tabbedPane.addTab("Accounts", accountPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Load data from files
        loadProducts();
        loadAccounts();

        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private JPanel createProductPanel() {
        JPanel productPanel = new JPanel(new BorderLayout());
        productTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Quantity", "Cost Price"}, 0);
        productTable = new JTable(productTableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make the table non-editable
            }
        };
        productTable.setBackground(new Color(0x045B62)); // Table background color
        productTable.setForeground(Color.WHITE);
        productTable.setEnabled(true); // Enable editing
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Set selection mode to single selection
        productPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton addProductButton = new JButton("Add Product");
        addProductButton.addActionListener(e -> showProductForm(null));
        JButton saveProductButton = new JButton("Save and Exit");
        saveProductButton.addActionListener(e -> {
            int confirmed = JOptionPane.showConfirmDialog(null, "Are you sure you want to save and exit?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirmed == JOptionPane.YES_OPTION) {
                saveProducts(); // Call the saveProducts method
                System.exit(0); // Exit the application
            }
        });
        JButton deleteProductButton = new JButton("Delete Product");
        deleteProductButton.addActionListener(e -> {
            int confirmed = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this product?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if(confirmed == JOptionPane.YES_OPTION) {
                deleteProduct();
            }
        });

        buttonPanel.add(addProductButton);
        buttonPanel.add(saveProductButton);
        buttonPanel.add(deleteProductButton);
        productPanel.add(buttonPanel, BorderLayout.SOUTH);

        return productPanel;
    }

    private JPanel createAccountPanel() {
        JPanel accountPanel = new JPanel(new BorderLayout());
        accountTableModel = new DefaultTableModel(new String[]{"Name", "ID", "Phone Number", "Position"}, 0);
        accountTable = new JTable(accountTableModel) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make the table non-editable
            }
        };
    
        accountTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Allow row selection only
        accountTable.setBackground(new Color(0x045B62)); // Table background color
        accountTable.setForeground(Color.WHITE);
        accountPanel.add(new JScrollPane(accountTable), BorderLayout.CENTER);
    
        JPanel buttonPanel = new JPanel();
        JButton addAccountButton = new JButton("Add Account");
        addAccountButton.addActionListener(e -> showAccountForm(null));
        JButton saveAccountButton = new JButton("Save and Exit");
        saveAccountButton.addActionListener(e -> {
            int confirmed = JOptionPane.showConfirmDialog(null, "Are you sure you want to save and exit?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirmed == JOptionPane.YES_OPTION) {
                saveAccounts(); // Call the saveAccounts method
                System.exit(0); // Exit the application
            }
        });
    
        JButton deleteAccountButton = new JButton("Delete Account");
        deleteAccountButton.addActionListener(e -> {
            int confirmed = JOptionPane.showConfirmDialog(null, "Are you sure you want to remove account?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if(confirmed == JOptionPane.YES_OPTION) {
                deleteAccount();
            }
        });
        buttonPanel.add(addAccountButton);
        buttonPanel.add(saveAccountButton);
        buttonPanel.add(deleteAccountButton);
        accountPanel.add(buttonPanel, BorderLayout.SOUTH);
    
        return accountPanel;
    }
    
    

    private Product getSelectedProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow >= 0) {
            return products.get(selectedRow);
        }
        return null;
    }

    private Account getSelectedAccount() {
        int selectedRow = accountTable.getSelectedRow();
        if (selectedRow >= 0) {
            return accounts.get(selectedRow);
        }
        return null;
    }

    private void deleteProduct() {
        Product selectedProduct = getSelectedProduct();
        if (selectedProduct != null) {
            products.remove(selectedProduct);
            productTableModel.removeRow(productTable.getSelectedRow());
            saveProducts(); // Ensure the products.csv file is updated
        } else {
            showMessage("No product selected to delete.");
        }
    }

    private void deleteAccount() {
        Account selectedAccount = getSelectedAccount();
        if (selectedAccount != null) {
            accounts.remove(selectedAccount);
            accountTableModel.removeRow(accountTable.getSelectedRow());
            saveAccounts();
        } else {
            showMessage("No account selected to delete.");
        }
    }

    private void showProductForm(Product product) {
        JDialog dialog = new JDialog(this, product == null ? "Add Product" : "Save Product", true); // true for modal
        dialog.setSize(400, 300);
        dialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
    
        JTextField idField = new JTextField(product != null ? String.valueOf(product.getId()) : "");
        idField.setPreferredSize(new Dimension(200, 30)); // Set preferred width and height
    
        JTextField nameField = new JTextField(product != null ? product.getName() : "");
        nameField.setPreferredSize(new Dimension(200, 30));
    
        JTextField quantityField = new JTextField(product != null ? String.valueOf(product.getQuantity()) : "");
        quantityField.setPreferredSize(new Dimension(200, 30));
    
        JTextField costPriceField = new JTextField(product != null ? String.valueOf(product.getCostPrice()) : "");
        costPriceField.setPreferredSize(new Dimension(200, 30));
    
        // Add labels and text fields to the dialog
        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Product ID:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(idField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 1;
        dialog.add(new JLabel("Name:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(nameField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 2;
        dialog.add(new JLabel("Quantity:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(quantityField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 3;
        dialog.add(new JLabel("Cost Price:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(costPriceField, gbc);
    
        // Center the button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2; // Span across both columns
        gbc.anchor = GridBagConstraints.CENTER; // Center the button
        JButton addButton = new JButton(product == null ? "Add" : "Save");
        addButton.addActionListener(e -> {
            if (product == null) {
                if (addProduct(idField.getText(), nameField.getText(), quantityField.getText(), costPriceField.getText())) {
                    dialog.dispose(); // Close the dialog on success
                }
            } else {
                if (saveProduct(product, idField.getText(), nameField.getText(), quantityField.getText(), costPriceField.getText())) {
                    showMessage("You're all clear!"); // Show confirmation message
                    dialog.dispose(); // Close the dialog on success
                }
            }
        });
    
        dialog.add(addButton, gbc); // Add the button to the dialog
    
        dialog.setLocationRelativeTo(this); // Center the dialog above the main frame
        dialog.setVisible(true); // Make the dialog visible
    }
        

    private boolean addProduct(String idStr, String name, String quantityStr, String costPriceStr) {
        if (anyEmpty(idStr, name, quantityStr, costPriceStr) || !isNumeric(idStr) || !isNumeric(quantityStr) || !isDouble(costPriceStr)) {
            showMessage("Please fill out all fields correctly.");
            return false; // Keep the frame open
        }
    
        try {
            int id = Integer.parseInt(idStr);
            int quantity = Integer.parseInt(quantityStr);
            double costPrice = Double.parseDouble(costPriceStr);
    
            // Check for duplicate ID or name
            for (Product product : products) {
                if (product.getId() == id) {
                    throw new IllegalArgumentException("Product ID already exists.");
                }
                if (product.getName().equals(name)) {
                    throw new IllegalArgumentException("Product name already exists.");
                }
            }
    
            Product product = new Product(id, name, quantity, costPrice);
            products.add(product);
            productTableModel.addRow(new Object[]{product.getId(), product.getName(), product.getQuantity(), product.getCostPrice()});
            saveProducts();
            return true;
        } catch (NumberFormatException e) {
            showMessage("Invalid number format.");
            return false; // Keep the frame open
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage()); // Show duplicate error
            return false; // Keep the frame open
        }
    }

    
    private boolean saveProduct(Product product, String idStr, String name, String quantityStr, String costPriceStr) {
        // Input validation
        if (name.isEmpty() || idStr.isEmpty() || quantityStr.isEmpty() || costPriceStr.isEmpty()) {
            throw new IllegalArgumentException("Name, ID, Quantity, and Cost Price cannot be empty.");
        }
    
        // Validate and parse quantity and cost price
        int quantity;
        double costPrice;
        try {
            quantity = Integer.parseInt(quantityStr);
            costPrice = Double.parseDouble(costPriceStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Quantity must be a number and Cost Price must be a valid decimal.");
        }
    
        // Check if a product with the same ID already exists
        if (productExists(idStr)) {
            throw new IllegalArgumentException("A product with this ID already exists.");
        }
    
        // Update the product attributes
        product.setId(Integer.parseInt(idStr)); // Assuming ID is an integer
        product.setName(name);
        product.setQuantity(quantity);
        product.setCostPrice(costPrice);
    
        // Persist the product (you'll implement this method)
        saveProducts(); // Implement the actual saving logic
    
        return true; // Indicate success
    }
    
    // Example method to check if a product exists (you'll need to implement the logic)
    private boolean productExists(String idStr) {
        int rowCount = productTableModel.getRowCount();
        
        for (int i = 0; i < rowCount; i++) {
            // Assuming the ID is in the first column (index 0)
            String productId = (String) productTableModel.getValueAt(i, 0); 
            
            if (productId.equals(idStr)) {
                return true; // Product exists
            }
        }
        return false; // Product does not exist
    }

    private boolean saveAccount(Account account, String name, String idStr, String phoneNumber, String position, String countryCode) {
        // Validate the inputs
        if (name.isEmpty() || idStr.isEmpty() || phoneNumber.isEmpty()) {
            throw new IllegalArgumentException("Name, ID, and Phone Number cannot be empty.");
        }
    
        // Check if ID is a valid number
        if (!isNumeric(idStr)) {
            throw new IllegalArgumentException("ID must be a valid number.");
        }
    
        // Check if phone number is a valid number
        if (!isNumeric(phoneNumber)) {
            throw new IllegalArgumentException("Phone Number must be a valid number.");
        }
    
        // Assuming you have methods to check for existing accounts
        if (accountExists(idStr)) {
            throw new IllegalArgumentException("An account with this ID already exists.");
        }
        
        // Update the account attributes
        account.setName(name);
        account.setId(idStr);
        account.setPhoneNumber(countryCode + " " + phoneNumber); // Combine country code and phone number
        account.setPosition(position);
        
        // Optionally, save the account to a list or database
        saveAccounts(); // Implement this method to persist changes
        
        return true; // Indicate success
    }
    
    
    // Example method to check if an account exists
    private boolean accountExists(String idStr) {

            int rowCount = accountTableModel.getRowCount();
            
            for (int i = 0; i < rowCount; i++) {
                // Assuming the ID is in the first column (index 0)
                String productId = (String) accountTableModel.getValueAt(i, 1); 
                
                if (productId.equals(idStr)) {
                    return true; // Account exists
                }
            }
            return false; // Account does not exist
    }
      

    private void showAccountForm(Account account) {
        JDialog dialog = new JDialog(this, account == null ? "Add Account" : "Save Account", true); // true for modal
        dialog.setLayout(new GridBagLayout());
        dialog.setSize(400, 300);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
    
        JTextField nameField = new JTextField(account != null ? account.getName() : "");
        nameField.setPreferredSize(new Dimension(200, 30));
    
        JTextField idField = new JTextField(account != null ? account.getId() : "");
        idField.setPreferredSize(new Dimension(200, 30));
    
        JTextField phoneNumberField = new JTextField(account != null ? account.getPhoneNumber() : "");
        phoneNumberField.setPreferredSize(new Dimension(200, 30));
    
        String[] countryCodes = {
            "+1", "+20", "+27", "+30", "+31", "+32", "+33", "+34", "+36", "+39", "+40", "+41", "+43", "+44", "+45", "+46", "+47", "+48", "+49", "+500", "+501", "+502", "+503", "+504", "+505", "+506", "+507", "+508", "+509", "+51", "+52", "+53", "+54", "+55", "+56", "+57", "+58", "+590", "+591", "+592", "+593", "+594", "+595", "+596", "+597", "+598", "+599", "+60", "+61", "+62", "+63", "+64", "+65", "+66", "+670", "+672", "+673", "+674", "+675", "+676", "+677", "+678", "+679", "+680", "+681", "+682", "+683", "+684", "+685", "+686", "+687", "+688", "+689", "+690", "+691", "+692", "+693", "+694", "+695", "+696", "+697", "+698", "+699", "+7", "+81", "+82", "+84", "+850", "+851", "+852", "+853", "+854", "+855", "+856", "+857", "+858", "+859", "+86", "+870", "+871", "+872", "+873", "+874", "+875", "+876", "+877", "+878", "+879", "+880", "+881", "+882", "+883", "+884", "+885", "+886", "+887", "+888", "+889", "+89", "+90", "+91", "+92", "+93", "+94", "+95", "+960", "+961", "+962", "+963", "+964", "+965", "+966", "+967", "+968", "+969", "+970", "+971", "+972", "+973", "+974", "+975", "+976", "+977", "+978", "+979", "+98", "+991", "+992", "+993", "+994", "+995", "+996", "+997", "+998", "+999"
        };
        JComboBox<String> countryCodeCombo = new JComboBox<>(countryCodes);
        if (account != null) {
            String phoneWithCode = account.getPhoneNumber();
            phoneNumberField.setText(phoneWithCode.substring(phoneWithCode.indexOf(' ') + 1)); // Get number without code
            countryCodeCombo.setSelectedItem(phoneWithCode.substring(0, phoneWithCode.indexOf(' '))); // Get the selected code
        }
    
        String[] positions = { "Admin", "Staff", "User" };
        JComboBox<String> positionCombo = new JComboBox<>(positions);
        if (account != null) {
            positionCombo.setSelectedItem(account.getPosition());
        }
    
        // Add labels and text fields to the dialog
        gbc.gridx = 0;
        gbc.gridy = 0;
        dialog.add(new JLabel("Name:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(nameField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 1;
        dialog.add(new JLabel("ID:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(idField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 2;
        dialog.add(new JLabel("Phone Number:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(phoneNumberField, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 3;
        dialog.add(new JLabel("Country Code:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(countryCodeCombo, gbc);
    
        gbc.gridx = 0;
        gbc.gridy = 4;
        dialog.add(new JLabel("Position:"), gbc);
    
        gbc.gridx = 1;
        dialog.add(positionCombo, gbc);
    
        // Center the button
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2; // Span across both columns
        gbc.anchor = GridBagConstraints.CENTER; // Center the button
        JButton saveButton = new JButton(account == null ? "Add" : "Save");
        saveButton.addActionListener(e -> {
            if (account == null) {
                if (addAccount(nameField.getText(), idField.getText(), phoneNumberField.getText(), (String) positionCombo.getSelectedItem(), (String) countryCodeCombo.getSelectedItem())) {
                    showMessage("You're all clear!"); // Show confirmation message
                    dialog.dispose(); // Close the dialog on success
                }
            } else {
                if (saveAccount(account, nameField.getText(), idField.getText(), phoneNumberField.getText(), (String) positionCombo.getSelectedItem(), (String) countryCodeCombo.getSelectedItem())) {
                    showMessage("You're all clear!"); // Show confirmation message
                    dialog.dispose(); // Close the dialog on success
                }
            }
        });
    
        dialog.add(saveButton, gbc); // Add the button to the dialog
    
        dialog.setLocationRelativeTo(this); // Center the dialog above the main frame
        dialog.setVisible(true); // Make the dialog visible
    }
        
    private boolean addAccount(String name, String id, String phoneNumber, String position, String countryCode) {
        if (anyEmpty(name, id, phoneNumber) || !isNumeric(id)) {
            showMessage("Please fill out all fields correctly.");
            return false; // Keep the frame open
        }
    
        // Check for duplicate ID
        for (Account account : accounts) {
            if (account.getId().equals(id)) {
                showMessage("Account ID already exists.");
                return false; // Keep the frame open
            }
        }
    
        try {
            Account account = new Account(name, id, countryCode + " " + phoneNumber, position);
            accounts.add(account);
            accountTableModel.addRow(new Object[]{account.getName(), account.getId(), account.getPhoneNumber(), account.getPosition()});
            saveAccounts();
            return true;
        } catch (Exception e) {
            showMessage("Error adding account: " + e.getMessage());
            return false; // Keep the frame open
        }
    }
    
    

    private void loadProducts() {
        try (BufferedReader reader = new BufferedReader(new FileReader("products.csv"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Product product = new Product(Integer.parseInt(values[0]), values[1], Integer.parseInt(values[2]), Double.parseDouble(values[3]));
                products.add(product);
                productTableModel.addRow(new Object[]{product.getId(), product.getName(), product.getQuantity(), product.getCostPrice()});
            }
        } catch (IOException e) {
            System.err.println("Error loading products: " + e.getMessage());
        }
    }

    private void loadAccounts() {
        try (BufferedReader reader = new BufferedReader(new FileReader("accounts.csv"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] values = line.split(",");
                Account account = new Account(values[0], values[1], values[2], values[3]);
                accounts.add(account);
                accountTableModel.addRow(new Object[]{account.getName(), account.getId(), account.getPhoneNumber(), account.getPosition()});
            }
        } catch (IOException e) {
            System.err.println("Error loading accounts: " + e.getMessage());
        }
    }

    private void saveProducts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("products.csv"))) { // Changed to products.csv
            for (Product product : products) {
                writer.write(product.getId() + "," + product.getName() + "," + product.getQuantity() + "," + product.getCostPrice());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving products: " + e.getMessage());
        }
    }

    private void saveAccounts() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("accounts.csv"))) {
            for (Account account : accounts) {
                writer.write(account.getName() + "," + account.getId() + "," + account.getPhoneNumber() + "," + account.getPosition());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving accounts: " + e.getMessage());
        }
    }

    private boolean anyEmpty(String... fields) {
        for (String field : fields) {
            if (field == null || field.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean isNumeric(String str) {
        return str != null && str.matches("\\d+");
    }

    private boolean isDouble(String str) {
        return str != null && str.matches("\\d+(\\.\\d+)?");
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {
        new InventoryManagementSystem();
    }
}

class Product {
    private int id;
    private String name;
    private int quantity;
    private double costPrice;

    public Product(int id, String name, int quantity, double costPrice) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.costPrice = costPrice;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(double costPrice) {
        this.costPrice = costPrice;
    }
}

class Account {
    private String name;
    private String id;
    private String phoneNumber;
    private String position;

    public Account(String name, String id, String phoneNumber, String position) {
        this.name = name;
        this.id = id;
        this.phoneNumber = phoneNumber;
        this.position = position;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }
}








