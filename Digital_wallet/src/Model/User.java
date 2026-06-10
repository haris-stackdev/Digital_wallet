package Model;

public class User extends Person {
    private Wallet wallet;

    public User(String id, String name, String password) {
        super(id, name, password);
        this.wallet = new Wallet();
    }

    public Wallet getWallet()
    { return wallet; }
}
