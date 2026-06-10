package Model;

import java.util.ArrayList;

public class Admin extends Person {

    public Admin(String id, String name, String password) {
        super(id, name, password);
    }
 //function to view all users (admin function)
    public void viewAllUsers(ArrayList<User> users) {
        if (users.isEmpty())
        {
            System.out.println("No users registered.");
            return;
        }
        System.out.println("  ALL USERS ");
        for (User u: users) {
            System.out.println("ID: " + u.getId()+ " Name: " + u.getName()+
                               " Balance: " + u.getWallet().getBalance());
        }
    }
//dynamic memory for // (to delete user admin)
    //using lambda expression instead of enhanced for-loop
    public boolean deleteUser(ArrayList<User> users, String targetId) {
        return users.removeIf(u -> u.getId().equals(targetId));
    }
//function to view all transactions for admin
    public void viewUserTransactions(ArrayList<User> users, String targetId) {
        for (User u : users) {
            if (u.getId().equals(targetId)) {
                System.out.println("Transactions for "+u.getName()+":");
                u.getWallet().showTransactions();
                return;
            }
        }
        System.out.println("User not found.");
    }
}
