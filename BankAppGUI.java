import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.io.*;
import java.util.*;

// BankAccount class represents each user's account
class BankAccount implements Serializable {
    private String accountNumber;
    private String name;
    private double balance;
    private boolean kycDone;
    private List<String> transactions;

    public BankAccount(String accountNumber, String name, double balance, boolean kycDone) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.balance = balance;
        this.kycDone = kycDone;
        this.transactions = new ArrayList<>();
        transactions.add("Account created with balance: Rs. " + balance);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public double getBalance() { return balance; }
    public boolean isKycDone() { return kycDone; }
    public List<String> getTransactions() { return transactions; }

    public void deposit(double amount) {
        balance += amount;
        transactions.add("Deposited Rs. " + amount + " | Balance: Rs. " + balance);
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            transactions.add("Withdrew Rs. " + amount + " | Balance: Rs. " + balance);
            return true;
        }
        return false;
    }

    public String toString() {
        return "Account No: " + accountNumber + ", Name: " + name +
                ", Balance: Rs. " + balance + ", KYC: " + (kycDone ? "Done" : "Pending");
    }
}

// SavingsAccount with minimum balance validation
class SavingsAccount extends BankAccount {
    private static final double MIN_BALANCE = 500.0;

    public SavingsAccount(String accNo, String name, double balance, boolean kycDone) {
        super(accNo, name, balance, kycDone);
    }

    public boolean withdraw(double amount) {
        if (getBalance() - amount >= MIN_BALANCE) {
            return super.withdraw(amount);
        }
        return false;
    }
}

// BankSystem class manages all accounts and data storage
class BankSystem {
    private Map<String, BankAccount> accounts = new HashMap<>();
    private static final String FILE_NAME = "bank_data.ser";

    public BankSystem() {
        loadFromFile();
    }

    public void addAccount(BankAccount acc) {
        accounts.put(acc.getAccountNumber(), acc);
        saveToFile();
    }

    public BankAccount getAccount(String accNo) {
        return accounts.get(accNo);
    }

    public Collection<BankAccount> getAllAccounts() {
        return accounts.values();
    }

    public boolean transfer(String fromAcc, String toAcc, double amount) {
        BankAccount sender = getAccount(fromAcc);
        BankAccount receiver = getAccount(toAcc);

        if (sender != null && receiver != null && sender.withdraw(amount)) {
            receiver.deposit(amount);
            sender.getTransactions().add("Transferred Rs. " + amount + " to " + toAcc);
            receiver.getTransactions().add("Received Rs. " + amount + " from " + fromAcc);
            saveToFile();
            return true;
        }
        return false;
    }

    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(accounts);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                accounts = (Map<String, BankAccount>) ois.readObject();
            } catch (Exception e) {
                System.out.println("Error loading data: " + e.getMessage());
            }
        }
    }
}

// Main GUI class
public class BankAppGUI extends JFrame implements ActionListener {
    private BankSystem bank = new BankSystem();

    private JTextField accNoField, nameField, amountField, toAccField;
    private JCheckBox kycCheck;
    private JTextArea outputArea;
    private JButton createBtn, depositBtn, withdrawBtn, balanceBtn, statementBtn, showAllBtn, transferBtn;

    public BankAppGUI() {
        setTitle("Simple Banking System");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        inputPanel.add(new JLabel("Account Number:"));
        accNoField = new JTextField();
        inputPanel.add(accNoField);

        inputPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("Amount:"));
        amountField = new JTextField();
        inputPanel.add(amountField);

        inputPanel.add(new JLabel("Transfer To (Acc No):"));
        toAccField = new JTextField();
        inputPanel.add(toAccField);

        inputPanel.add(new JLabel("KYC Completed:"));
        kycCheck = new JCheckBox("Yes");
        inputPanel.add(kycCheck);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 5, 5));
        createBtn = new JButton("Create");
        depositBtn = new JButton("Deposit");
        withdrawBtn = new JButton("Withdraw");
        balanceBtn = new JButton("Balance");
        statementBtn = new JButton("Statement");
        transferBtn = new JButton("Transfer");
        showAllBtn = new JButton("Show All");

        buttonPanel.add(createBtn);
        buttonPanel.add(depositBtn);
        buttonPanel.add(withdrawBtn);
        buttonPanel.add(balanceBtn);
        buttonPanel.add(statementBtn);
        buttonPanel.add(transferBtn);
        buttonPanel.add(showAllBtn);

        // Event listeners
        JButton[] buttons = { createBtn, depositBtn, withdrawBtn, balanceBtn, statementBtn, transferBtn, showAllBtn };
        for (JButton b : buttons) b.addActionListener(this);

        // Output area
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(outputArea);

        add(inputPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            String accNo = accNoField.getText().trim();
            String name = nameField.getText().trim();
            String amtText = amountField.getText().trim();
            String toAcc = toAccField.getText().trim();
            boolean kyc = kycCheck.isSelected();
            double amount = amtText.isEmpty() ? 0 : Double.parseDouble(amtText);

            if (e.getSource() == createBtn) {
                if (!accNo.isEmpty() && !name.isEmpty() && kyc) {
                    BankAccount acc = new SavingsAccount(accNo, name, amount, true);
                    bank.addAccount(acc);
                    outputArea.setText("Account created successfully:\n" + acc);
                } else {
                    outputArea.setText("Please enter all details and complete KYC.");
                }

            } else if (e.getSource() == depositBtn) {
                BankAccount acc = bank.getAccount(accNo);
                if (acc != null) {
                    acc.deposit(amount);
                    bank.saveToFile();
                    outputArea.setText("Deposit successful.\nNew Balance: Rs. " + acc.getBalance());
                } else {
                    outputArea.setText("Account not found.");
                }

            } else if (e.getSource() == withdrawBtn) {
                BankAccount acc = bank.getAccount(accNo);
                if (acc != null && acc.withdraw(amount)) {
                    bank.saveToFile();
                    outputArea.setText("Withdrawal successful.\nNew Balance: Rs. " + acc.getBalance());
                } else {
                    outputArea.setText("Insufficient balance or account not found.");
                }

            } else if (e.getSource() == balanceBtn) {
                BankAccount acc = bank.getAccount(accNo);
                if (acc != null)
                    outputArea.setText("Current Balance: Rs. " + acc.getBalance());
                else
                    outputArea.setText("Account not found.");

            } else if (e.getSource() == statementBtn) {
                BankAccount acc = bank.getAccount(accNo);
                if (acc != null) {
                    StringBuilder sb = new StringBuilder("Transaction History:\n");
                    for (String t : acc.getTransactions()) sb.append(t).append("\n");
                    outputArea.setText(sb.toString());
                } else {
                    outputArea.setText("Account not found.");
                }

            } else if (e.getSource() == transferBtn) {
                if (bank.transfer(accNo, toAcc, amount)) {
                    outputArea.setText("Transfer successful.\n" +
                            "Amount Rs. " + amount + " transferred from " + accNo + " to " + toAcc);
                } else {
                    outputArea.setText("Transfer failed. Check account numbers or balance.");
                }

            } else if (e.getSource() == showAllBtn) {
                StringBuilder sb = new StringBuilder("All Accounts:\n");
                for (BankAccount acc : bank.getAllAccounts()) sb.append(acc).append("\n");
                outputArea.setText(sb.toString());
            }

            // Auto reset input fields after operation
            accNoField.setText("");
            nameField.setText("");
            amountField.setText("");
            toAccField.setText("");
            kycCheck.setSelected(false);

        } catch (NumberFormatException ex) {
            outputArea.setText("Please enter a valid amount.");
        } catch (Exception ex) {
            outputArea.setText("Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BankAppGUI().setVisible(true));
    }
}
