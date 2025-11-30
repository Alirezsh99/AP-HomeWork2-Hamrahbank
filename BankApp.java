import java.util.ArrayList;
import java.util.Scanner;

public class BankApp {
    private ArrayList<User> users = new ArrayList<>();
    private User currentUser = null;
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        BankApp bank = new BankApp();
        bank.run();
    }

    public void run() {
        System.out.println("Welcome to Hamrah Bank!");
        System.out.println("Available commands:");
        System.out.println("register <username> <password> <fullname> <phone> <email>");
        System.out.println("login <username> <password>");
        System.out.println("show balance");
        System.out.println("deposit <amount>");
        System.out.println("withdraw <amount>");
        System.out.println("transfer <cardnumber> <amount>");
        System.out.println("logout");
        System.out.println("exit");
        System.out.println();

        while (true) {
            System.out.print("Enter command: ");
            String input = scanner.nextLine().trim();

            if (input.equals("exit")) {
                System.out.println("Goodbye!");
                break;
            }

            processCommand(input);
        }
    }

    private void processCommand(String input) {
        String[] parts = input.split(" ");
        String command = parts[0];

        switch (command) {
            case "register":
                if (parts.length == 7) {
                    register(parts[1], parts[2], parts[3] + " " + parts[4], parts[5], parts[6]);
                } else {
                    System.out.println("Error: Invalid register format");
                }
                break;
            case "login":
                if (parts.length == 3) {
                    login(parts[1], parts[2]);
                } else {
                    System.out.println("Error: Invalid login format");
                }
                break;
            case "show":
                if (parts.length == 2 && parts[1].equals("balance")) {
                    showBalance();
                } else {
                    System.out.println("Error: Invalid command");
                }
                break;
            case "deposit":
                if (parts.length == 2) {
                    deposit(parts[1]);
                } else {
                    System.out.println("Error: Invalid deposit format");
                }
                break;
            case "withdraw":
                if (parts.length == 2) {
                    withdraw(parts[1]);
                } else {
                    System.out.println("Error: Invalid withdraw format");
                }
                break;
            case "transfer":
                if (parts.length == 3) {
                    transfer(parts[1], parts[2]);
                } else {
                    System.out.println("Error: Invalid transfer format");
                }
                break;
            case "logout":
                logout();
                break;
            default:
                System.out.println("Error: Unknown command");
        }
    }

    private void register(String username, String password, String fullName, String phone, String email) {
        if (findUserByUsername(username) != null) {
            System.out.println("Error: username already exists");
            return;
        }

        if (!validatePassword(password)) {
            System.out.println("Error: invalid password");
            return;
        }

        if (!validatePhone(phone)) {
            System.out.println("Error: invalid phone number");
            return;
        }

        if (!validateEmail(email)) {
            System.out.println("Error: invalid email");
            return;
        }

        String cardNumber = generateUniqueCardNumber();
        User user = new User(fullName, phone, username, password, email, cardNumber);
        users.add(user);

        System.out.println("Registered successfully.");
        System.out.println("Assigned card number: " + user.getCardNumber());
    }

    private void login(String username, String password) {
        User user = findUserByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            System.out.println("Error: invalid username or password");
            return;
        }

        currentUser = user;
        System.out.println("Login successful.");
    }

    private void showBalance() {
        if (currentUser == null) {
            System.out.println("Error: You should login first.");
            return;
        }

        System.out.println("Current balance: " + currentUser.getBalance());
    }

    private void deposit(String amountStr) {
        if (currentUser == null) {
            System.out.println("Error: You should login first.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: invalid amount");
                return;
            }

            currentUser.deposit(amount);
            System.out.println("Deposit successful. Current balance: " + currentUser.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount");
        }
    }

    private void withdraw(String amountStr) {
        if (currentUser == null) {
            System.out.println("Error: You should login first.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: invalid amount");
                return;
            }

            if (!currentUser.withdraw(amount)) {
                System.out.println("Error: insufficient balance");
                return;
            }

            System.out.println("Withdrawal successful. Current balance: " + currentUser.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount");
        }
    }

    private void transfer(String cardNumber, String amountStr) {
        if (currentUser == null) {
            System.out.println("Error: You should login first.");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                System.out.println("Error: invalid amount");
                return;
            }

            User receiver = findUserByCardNumber(cardNumber);
            if (receiver == null) {
                System.out.println("Error: invalid card number");
                return;
            }

            if (!currentUser.withdraw(amount)) {
                System.out.println("Error: insufficient balance");
                return;
            }

            receiver.deposit(amount);
            System.out.println("Transferred successfully.");
        } catch (NumberFormatException e) {
            System.out.println("Error: invalid amount");
        }
    }

    private void logout() {
        if (currentUser == null) {
            System.out.println("Error: no user is logged in");
            return;
        }

        currentUser = null;
        System.out.println("Logout successful.");
    }

    private boolean validatePassword(String password) {
        if (password.length() < 8) return false;

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if ("@!$?&".indexOf(c) >= 0) hasSpecial = true;
        }

        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    private boolean validatePhone(String phone) {
        if (phone.length() != 11 || !phone.startsWith("09")) return false;

        for (char c : phone.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }

        return true;
    }

    private boolean validateEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 0 || email.charAt(0) == '.') return false;

        String domain = email.substring(atIndex + 1);
        return domain.equals("aut.com");
    }

    private String generateUniqueCardNumber() {
        String cardNumber;
        do {
            cardNumber = "6037" + String.format("%012d", (long)(Math.random() * 1000000000000L));
        } while (findUserByCardNumber(cardNumber) != null);
        return cardNumber;
    }

    private User findUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private User findUserByCardNumber(String cardNumber) {
        for (User user : users) {
            if (user.getCardNumber().equals(cardNumber)) {
                return user;
            }
        }
        return null;
    }
}
