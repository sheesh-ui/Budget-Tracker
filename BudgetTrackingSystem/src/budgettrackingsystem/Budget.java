package budgettrackingsystem;

import java.sql.Date;

public class Budget {
    private int id;
    private int userId;
    private Date date;
    private String category;
    private String description;
    private double amount;
    private String type; // INCOME or EXPENSE

    public Budget(int id, int userId, Date date, String category, String description, double amount, String type) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.category = category;
        this.description = description;
        this.amount = amount;
        this.type = type;
    }

    // getters and setters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public Date getDate() { return date; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getType() { return type; }
}