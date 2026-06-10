package Transactions;
//implementation
public class deposit extends Transaction {
    public deposit(double amount)
    { super(amount); }

    @Override
    public String getType() 
    { return "Deposit"; }
}
