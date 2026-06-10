package Main;

import Model.Admin;
import Model.User;
import java.util.ArrayList;
import java.util.Scanner;

public class DigitalWalletSystem {

    private static ArrayList<User>  users  = new ArrayList<>();
    private static ArrayList<Admin> admins = new ArrayList<>();
    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Pre-load a default admin so the system is usable from the start
        admins.add(new Admin("admin1", "Haris", "1122"));

        while (true) {
            System.out.println("\n===== DIGITAL WALLET =====");
            System.out.println("1. Register as User");
            System.out.println("2. Login as User");
            System.out.println("3. Login as Admin");
            System.out.println("4. Exit");
            System.out.print("Choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    register();
                    break;
                case 2:
                    User user = userLogin();
                    if (user != null) userMenu(user);
                    break;
                case 3:
                    Admin admin = adminLogin();
                    if (admin != null) adminMenu(admin);
                    break;
                case 4:
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    
    //  REGISTRATION
   

    private static void register() {
        System.out.print("Enter User ID: ");
        String id = sc.next();

        if (findUser(id) != null) {
            System.out.println("User ID already exists!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.next();
        System.out.print("Enter Password: ");
        String pass = sc.next();

        users.add(new User(id, name, pass));
        System.out.println("User Registered Successfully!");
    }

  
    //  USER LOGIN & MENU
   

    private static User userLogin() {
        System.out.print("Enter User ID: ");
        String id = sc.next();
        System.out.print("Enter Password: ");
        String pass = sc.next();

        for (User u : users) {
            if (u.getId().equals(id) && u.getPassword().equals(pass)) {
                System.out.println("Welcome " + u.getName() + "!");
                return u;
            }
        }
        System.out.println("Invalid credentials!");
        return null;
    }

    private static void userMenu(User user) {
        while (true) {
            System.out.println("\n--- USER MENU ---");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Check Balance");
            System.out.println("5. Transaction History");
            System.out.println("6. Logout");
            System.out.print("Choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter amount: ");
                    double dep = sc.nextDouble();
                    if (dep <= 0) { System.out.println("Amount must be positive!"); break; }
                    user.getWallet().deposit(dep);
                    System.out.println("Deposited successfully!");
                    break;

                case 2:
                    System.out.print("Enter amount: ");
                    double wd = sc.nextDouble();
                    if (wd <= 0) { System.out.println("Amount must be positive!"); break; }
                    if (!user.getWallet().withdraw(wd))
                        System.out.println("Insufficient balance!");
                    else
                        System.out.println("Withdrawn successfully!");
                    break;

                case 3:
                    System.out.print("Enter Receiver ID: ");
                    String rid = sc.next();
                    if (rid.equals(user.getId())) {
                        System.out.println("Cannot transfer to yourself!");
                        break;
                    }
                    User receiver = findUser(rid);
                    if (receiver == null) { System.out.println("User not found!"); break; }
                    System.out.print("Enter amount: ");
                    double amt = sc.nextDouble();
                    if (amt <= 0) { System.out.println("Amount must be positive!"); break; }
                    if (user.getWallet().transfer(receiver.getWallet(), amt, rid))
                        System.out.println("Transfer successful!");
                    else
                        System.out.println("Insufficient balance!");
                    break;

                case 4:
                    System.out.println("Balance: " + user.getWallet().getBalance());
                    break;

                case 5:
                    user.getWallet().showTransactions();
                    break;

                case 6:
                    System.out.println("Logged out.");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    
    //  ADMIN LOGIN & MENU
    

    private static Admin adminLogin() {
        System.out.print("Enter Admin ID: ");
        String id = sc.next();
        System.out.print("Enter Password: ");
        String pass = sc.next();

        for (Admin a : admins) {
            if (a.getId().equals(id) && a.getPassword().equals(pass)) {
                System.out.println("Welcome Admin " + a.getName() + "!");
                return a;
            }
        }
        System.out.println("Invalid admin credentials!");
        return null;
    }

    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1. View All Users");
            System.out.println("2. Delete a User");
            System.out.println("3. View User Transactions");
            System.out.println("4. Logout");
            System.out.print("Choice: ");

            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    admin.viewAllUsers(users);
                    break;

                case 2:
                    System.out.print("Enter User ID to delete: ");
                    String delId = sc.next();
                    admin.deleteUser(users, delId);
                    break;

                case 3:
                    System.out.print("Enter User ID: ");
                    String txId = sc.next();
                    admin.viewUserTransactions(users, txId);
                    break;

                case 4:
                    System.out.println("Admin logged out.");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

  
    //  HELPER
    

    private static User findUser(String id) {
        for (User u : users) {
            if (u.getId().equals(id)) return u;
        }
        return null;
    }
}