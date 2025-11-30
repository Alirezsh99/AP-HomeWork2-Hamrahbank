class User {
    private String name;
    private String phoneNumber;
    private String username;
    private String password;
    private String cardNumber;
    private String email;
    private double balance;

    public User(String name, String phoneNumber, String username, String password, String email, String cardNumber) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.username = username;
        this.password = password;
        this.email = email;
        this.balance = 0.0;
        this.cardNumber = cardNumber;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public String getEmail() {
        return email;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public String getInfo() {
        return "Username: " + username + ", Name: " + name + ", Phone: " + phoneNumber + ", Email: " + email + ", Card: " + cardNumber + ", Balance: " + balance;
    }
}
