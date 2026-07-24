package ui;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import model.Account;
import model.AccountType;
import model.Transaction;
import model.User;
import services.AdminService;
import services.AuthService;
import services.BankService;
import storage.BankDatabase;
import storage.DataStore;
import utils.MoneyUtil;

public class BankVaultApp {
    private final Scanner scanner = new Scanner(System.in);
    private final AuthService authService;
    private final BankService bankService;
    private final AdminService adminService;

    public BankVaultApp() {
        DataStore dataStore = new DataStore(Path.of("data"));
        BankDatabase database = dataStore.load();
        authService = new AuthService(database, dataStore);
        bankService = new BankService(database, dataStore);
        adminService = new AdminService(database, dataStore);
    }

    public static void main(String[] args) {
        new BankVaultApp().run();
    }

    private void run() {
        System.out.println("Welcome to BankVault");
        while (true) {
            System.out.println();
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            String choice = prompt("Choose: ");
            try {
                if ("1".equals(choice)) {
                    register();
                } else if ("2".equals(choice)) {
                    login();
                } else if ("3".equals(choice)) {
                    System.out.println("Goodbye.");
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void register() {
        String name = prompt("Full name: ");
        String username = prompt("Username: ");
        String password = prompt("Password: ");
        User user = authService.register(name, username, password);
        System.out.println("Registered " + user.getUsername() + ". You can now log in.");
    }

    private void login() {
        String username = prompt("Username: ");
        String password = prompt("Password: ");
        User user = authService.login(username, password);
        System.out.println("Logged in as " + user.getName() + ".");
        if (user.isAdmin()) {
            adminMenu(user);
        } else {
            customerMenu(user);
        }
    }

    private void customerMenu(User user) {
        while (authService.getCurrentUser() != null) {
            System.out.println();
            System.out.println("Customer Menu");
            System.out.println("1. Create checking account");
            System.out.println("2. Create savings account");
            System.out.println("3. View balances");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer to another user");
            System.out.println("7. Transaction history");
            System.out.println("8. Search transactions");
            System.out.println("9. Apply monthly savings interest");
            System.out.println("10. Project savings balance");
            System.out.println("11. Export statement");
            System.out.println("12. Logout");
            try {
                handleCustomerChoice(user, prompt("Choose: "));
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void handleCustomerChoice(User user, String choice) {
        if ("1".equals(choice)) {
            printAccount(bankService.createAccount(user, AccountType.CHECKING));
        } else if ("2".equals(choice)) {
            printAccount(bankService.createAccount(user, AccountType.SAVINGS));
        } else if ("3".equals(choice)) {
            printAccounts(user);
        } else if ("4".equals(choice)) {
            bankService.deposit(user, prompt("Account ID: "), promptAmount("Amount: "));
            System.out.println("Deposit complete.");
        } else if ("5".equals(choice)) {
            bankService.withdraw(user, prompt("Account ID: "), promptAmount("Amount: "));
            System.out.println("Withdrawal complete.");
        } else if ("6".equals(choice)) {
            bankService.transfer(user, prompt("From account ID: "), prompt("Recipient username: "), promptAmount("Amount: "));
            System.out.println("Transfer complete.");
        } else if ("7".equals(choice)) {
            printTransactions(bankService.getTransactions(user));
        } else if ("8".equals(choice)) {
            printTransactions(bankService.searchTransactions(user, prompt("Search keyword: ")));
        } else if ("9".equals(choice)) {
            bankService.applyMonthlyInterest(user, prompt("Savings account ID: "));
            System.out.println("Monthly interest applied.");
        } else if ("10".equals(choice)) {
            projectBalance(user);
        } else if ("11".equals(choice)) {
            Path path = bankService.exportStatement(user, Path.of("data", "statements"));
            System.out.println("Statement exported to " + path.toAbsolutePath());
        } else if ("12".equals(choice)) {
            authService.logout();
            System.out.println("Logged out.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void adminMenu(User admin) {
        while (authService.getCurrentUser() != null) {
            System.out.println();
            System.out.println("Admin Menu");
            System.out.println("1. View all customers");
            System.out.println("2. Search customers");
            System.out.println("3. Delete customer");
            System.out.println("4. Total bank assets");
            System.out.println("5. Total customers");
            System.out.println("6. Logout");
            try {
                handleAdminChoice(admin, prompt("Choose: "));
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void handleAdminChoice(User admin, String choice) {
        if ("1".equals(choice)) {
            printCustomers(adminService.getAllCustomers(admin));
        } else if ("2".equals(choice)) {
            printCustomers(adminService.searchCustomers(admin, prompt("Search keyword: ")));
        } else if ("3".equals(choice)) {
            adminService.deleteCustomer(admin, prompt("Customer username to delete: "));
            System.out.println("Customer deleted.");
        } else if ("4".equals(choice)) {
            System.out.println("Total assets: " + MoneyUtil.format(adminService.getTotalBankAssets(admin)));
        } else if ("5".equals(choice)) {
            System.out.println("Total customers: " + adminService.getTotalCustomers(admin));
        } else if ("6".equals(choice)) {
            authService.logout();
            System.out.println("Logged out.");
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private void printAccounts(User user) {
        List<Account> accounts = bankService.getAccounts(user);
        if (accounts.isEmpty()) {
            System.out.println("No accounts yet.");
            return;
        }
        for (Account account : accounts) {
            printAccount(account);
        }
    }

    private void printAccount(Account account) {
        System.out.println(account.getType() + " | " + account.getId() + " | " + MoneyUtil.format(account.getBalance()));
    }

    private void printTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        for (Transaction transaction : transactions) {
            System.out.println(bankService.formatTransaction(transaction));
        }
    }

    private void printCustomers(List<User> customers) {
        for (User customer : customers) {
            System.out.println(customer.getId() + " | " + customer.getUsername() + " | " + customer.getName()
                    + " | accounts: " + customer.getAccountIds().size()
                    + (customer.isAdmin() ? " | ADMIN" : ""));
        }
    }

    private void projectBalance(User user) {
        Account account = bankService.requireOwnedAccount(user, prompt("Savings account ID: "));
        if (account.getType() != AccountType.SAVINGS) {
            throw new IllegalArgumentException("Projected interest is only available for savings accounts.");
        }
        int months = Integer.parseInt(prompt("Months to project: "));
        System.out.println("Projected balance: " + MoneyUtil.format(account.projectBalance(months)));
    }

    private double promptAmount(String label) {
        return Double.parseDouble(prompt(label));
    }

    private String prompt(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }
}
