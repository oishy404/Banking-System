import java.io.*;
import java.util.*;

// ================= ABSTRACT ACCOUNT =================
abstract class Account {
    protected int id;
    protected String name;
    protected double balance;

    public Account(int id, String name, double balance) {
        this.id = id;
        this.name = name;
        this.balance = balance;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getBalance() { return balance; }

    public void setName(String name) { this.name = name; }

    public void deposit(double amount) {
        balance += amount;
    }

    public abstract void withdraw(double amount); // polymorphism

    public String toFileString() {
        return id + "," + name + "," + balance;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Balance: $" + balance;
    }
}

// ================= SAVINGS ACCOUNT =================
class SavingsAccount extends Account {

    public SavingsAccount(int id, String name, double balance) {
        super(id, name, balance);
    }

    @Override
    public void withdraw(double amount) {
        if (amount <= balance) {
            balance -= amount;
        } else {
            System.out.println("Insufficient balance!");
        }
    }
}

// ================= CURRENT ACCOUNT =================
class CurrentAccount extends Account {

    public CurrentAccount(int id, String name, double balance) {
        super(id, name, balance);
    }

    @Override
    public void withdraw(double amount) {
        // Allow overdraft up to -500
        if (balance - amount >= -500) {
            balance -= amount;
        } else {
            System.out.println("Overdraft limit exceeded!");
        }
    }
}

// ================= BANK SYSTEM =================
class BankSystem {
    private ArrayList<Account> accounts = new ArrayList<>();
    private final String FILE_NAME = "data.txt";

    // LOAD
    public void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                int id = Integer.parseInt(data[0]);
                String name = data[1];
                double balance = Double.parseDouble(data[2]);

                accounts.add(new SavingsAccount(id, name, balance));
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found. New file will be created.");
        } catch (Exception e) {
            System.out.println("Error loading file.");
        }
    }

    // SAVE
    public void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Account acc : accounts) {
                bw.write(acc.toFileString());
                bw.newLine();
            }
        } catch (Exception e) {
            System.out.println("Error saving file.");
        }
    }

    // ADD
    public void addAccount(Account acc) {
        accounts.add(acc);
        saveToFile(); // instant save
        System.out.println("Account added!");
    }

    // VIEW
    public void viewAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (Account acc : accounts) {
            System.out.println(acc);
        }
    }

    // FIND
    public Account findAccount(int id) {
        for (Account acc : accounts) {
            if (acc.getId() == id) return acc;
        }
        return null;
    }

    // UPDATE
    public void updateAccount(int id, String newName) {
        Account acc = findAccount(id);
        if (acc != null) {
            acc.setName(newName);
            saveToFile();
            System.out.println("Updated!");
        } else {
            System.out.println("Not found.");
        }
    }

    // DELETE
    public void deleteAccount(int id) {
        Account acc = findAccount(id);
        if (acc != null) {
            accounts.remove(acc);
            saveToFile();
            System.out.println("Deleted!");
        } else {
            System.out.println("Not found.");
        }
    }
}

// ================= MAIN =================
public class BankingSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BankSystem bank = new BankSystem();

        bank.loadFromFile();

        while (true) {
            System.out.println("\n===== BANK MENU =====");
            System.out.println("1. Add Account");
            System.out.println("2. View Accounts");
            System.out.println("3. Search Account");
            System.out.println("4. Update");
            System.out.println("5. Delete");
            System.out.println("6. Deposit");
            System.out.println("7. Withdraw");
            System.out.println("8. Exit");
            System.out.print("Choose: ");

            int ch = sc.nextInt();

            switch (ch) {
                case 1:
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Balance: ");
                    double bal = sc.nextDouble();

                    System.out.println("1. Savings  2. Current");
                    int type = sc.nextInt();

                    if (type == 1)
                        bank.addAccount(new SavingsAccount(id, name, bal));
                    else
                        bank.addAccount(new CurrentAccount(id, name, bal));
                    break;

                case 2:
                    bank.viewAccounts();
                    break;

                case 3:
                    System.out.print("Enter ID: ");
                    Account a = bank.findAccount(sc.nextInt());
                    System.out.println(a != null ? a : "Not found");
                    break;

                case 4:
                    System.out.print("Enter ID: ");
                    int uid = sc.nextInt();
                    sc.nextLine();
                    System.out.print("New Name: ");
                    bank.updateAccount(uid, sc.nextLine());
                    break;

                case 5:
                    System.out.print("Enter ID: ");
                    bank.deleteAccount(sc.nextInt());
                    break;

                case 6:
                    System.out.print("Enter ID: ");
                    Account d = bank.findAccount(sc.nextInt());
                    if (d != null) {
                        System.out.print("Amount: ");
                        d.deposit(sc.nextDouble());
                        bank.saveToFile();
                    }
                    break;

                case 7:
                    System.out.print("Enter ID: ");
                    Account w = bank.findAccount(sc.nextInt());
                    if (w != null) {
                        System.out.print("Amount: ");
                        w.withdraw(sc.nextDouble());
                        bank.saveToFile();
                    }
                    break;

                case 8:
                    System.out.println("Exiting...");
                    return;

                default:
                    System.out.println("Invalid!");
            }
        }
    }
}