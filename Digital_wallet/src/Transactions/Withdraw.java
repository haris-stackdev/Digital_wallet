package Transactions;
//implementation
public class Withdraw extends Transaction {
    public Withdraw(double amount) { super(amount); }

    @Override
    public String getType() { return "Withdraw"; }
}
  