package Transactions;
import java.util.Date;
//Abstract general class
public abstract class Transaction {
    protected double amount;
    protected Date date;

    public Transaction(double amount) {
        this.amount = amount;
        this.date = new Date();
    }

    public abstract String getType();
    public double getAmount() 
    { return amount; }
    public Date getDate()
    { return date; }
}
