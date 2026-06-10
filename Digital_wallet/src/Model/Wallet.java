package Model;

import Transactions.Transaction;
import Transactions.deposit;
import Transactions.Withdraw;
import Transactions.Transfer;
import java.util.ArrayList;

public class Wallet {
    private double balance;
    private ArrayList<Transaction> transactions;
    public Wallet() { 
        balance = 0;
        transactions = new ArrayList<>();
    }
    public void deposit(double amount) {
        balance += amount;
        transactions.add(new deposit(amount));
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            transactions.add(new Withdraw(amount));
            return true;
        }
        return false;
    }

    public boolean transfer(Wallet receiver, double amount, String receiverId) {
        if (balance >= amount) {
            balance -= amount;
            receiver.balance += amount;
            transactions.add(new Transfer(amount, receiverId));
            receiver.transactions.add(new deposit(amount));
            return true;
        }
        return false;
    }

    public double getBalance() 
    { return balance; }

    public ArrayList<Transaction>getTransactions()
    { 
        return transactions; 
    }
    public void showTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println(t.getType() + "Amount: " + t.getAmount()+" Date: "+t.getDate());
        }
    }
}
