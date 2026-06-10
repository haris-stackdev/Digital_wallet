package Model;

public class Person {
    protected String id;
    protected String name; 
    protected String password;
//constructor
    public Person(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getId()  
    { return id; }
    public String getPassword()
    { return password; }
    public String getName()   
    { return name; }
}
