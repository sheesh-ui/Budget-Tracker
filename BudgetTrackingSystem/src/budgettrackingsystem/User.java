package budgettrackingsystem;

public class User {
    private int id;
    private String username;
    private String fullname;

    public User(int id, String username, String fullname) {
        this.id = id;
        this.username = username;
        this.fullname = fullname;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullname() { return fullname; }
}
