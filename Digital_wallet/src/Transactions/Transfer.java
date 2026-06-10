package Transactions;
//implementaion
public class Transfer extends Transaction {
    private String receiverId;

    public Transfer(double amount, String receiverId) {
        super(amount);
        this.receiverId = receiverId;
    }

    @Override
    public String getType() 
    { return "Transfer to " + receiverId; }
}
