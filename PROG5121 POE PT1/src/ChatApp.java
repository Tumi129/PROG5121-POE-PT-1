import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * CHAT APP - PART ONE: REGISTRATION & LOGIN (CONSOLE VERSION)
 * 
 * This app lets a user:
 *   1. Register a new account (with validation for username, password, SA cell number)
 *   2. Login with their registered credentials
 * 
 * HOW TO RUN IN NETBEANS:
 *   - Create a new Java project
 *   - Create a class named ChatApp and paste this code (or rename your file to ChatApp.java)
 *   - Run the project
 */
// Fixed: Removed "public" so file name doesn't have to match ChatApp.java
class ChatApp {

    public static void main(String[] args) {
        Login loginSystem = new Login();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     WELCOME TO THE CHAT APP (pt.1)    ║");
        System.out.println("╚══════════════════════════════════════╝");
        
        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Register new account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");
            
            int choice = getIntInput(scanner);
            scanner.nextLine(); // consume newline
            
            switch (choice) {
                case 1:
                    System.out.println("\n--- REGISTER ---");
                    System.out.print("First name: ");
                    String firstName = scanner.nextLine().trim();
                    System.out.print("Last name: ");
                    String lastName = scanner.nextLine().trim();
                    System.out.print("Username (must contain '_' and max 5 chars): ");
                    String username = scanner.nextLine().trim();
                    System.out.print("Password (min 8 chars, 1 capital, 1 number, 1 special): ");
                    String password = scanner.nextLine();
                    System.out.print("Cell number (SA format: +27 followed by 9 digits, e.g. +27831234567): ");
                    String cellNumber = scanner.nextLine().trim();
                    
                    String regResult = loginSystem.registerUser(firstName, lastName, username, password, cellNumber);
                    System.out.println("\n" + regResult);
                    break;
                    
                case 2:
                    System.out.println("\n--- LOGIN ---");
                    System.out.print("Username: ");
                    String loginUser = scanner.nextLine().trim();
                    System.out.print("Password: ");
                    String loginPass = scanner.nextLine();
                    
                    String loginMessage = loginSystem.returnLoginStatus(loginUser, loginPass);
                    System.out.println("\n" + loginMessage);
                    break;
                    
                case 3:
                    System.out.println("Goodbye!");
                    running = false;
                    break;
                    
                default:
                    System.out.println("Invalid choice. Please enter 1, 2 or 3.");
            }
        }
        scanner.close();
    }
    
    private static int getIntInput(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}

// ============================================================
// USER CLASS - stores a single user's information
// ============================================================
class User {
    private String firstName;
    private String lastName;
    private String username;
    private String password;
    private String cellNumber;
    
    public User(String firstName, String lastName, String username, String password, String cellNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
        this.cellNumber = cellNumber;
    }
    
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getCellNumber() { return cellNumber; }
}

// ============================================================
// LOGIN CLASS - contains all 6 required methods
// ============================================================
class Login {
    private List<User> registeredUsers = new ArrayList<>();
    
    // METHOD 1: checkUserName
    // Returns true if username has an underscore (_) AND is max 5 characters long.
    public boolean checkUserName(String username) {
        if (username == null) return false;
        return username.contains("_") && username.length() <= 5;
    }
    
    // METHOD 2: checkPasswordComplexity
    // Returns true if password has:
    //   - at least 8 characters
    //   - at least 1 uppercase letter
    //   - at least 1 digit
    //   - at least 1 special character (anything not letter or digit)
    public boolean checkPasswordComplexity(String password) {
        if (password == null) return false;
        if (password.length() < 8) return false;
        
        boolean hasUpperCase = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpperCase = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }
        
        return hasUpperCase && hasDigit && hasSpecial;
    }
    
    // METHOD 3: checkCellPhoneNumber
    // Returns true if cell number matches South African format: +27 followed by exactly 9 digits.
    // Regex source: adapted from common SA number validation patterns (Stack Overflow)
    public boolean checkCellPhoneNumber(String cellNumber) {
        if (cellNumber == null) return false;
        String regex = "^\\+27[0-9]{9}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(cellNumber);
        return matcher.matches();
    }
    
    // METHOD 4: registerUser
    // Returns a String telling the user if registration worked or what exactly went wrong.
    public String registerUser(String firstName, String lastName, String username, String password, String cellNumber) {
        // Check for duplicate username
        for (User user : registeredUsers) {
            if (user.getUsername().equals(username)) {
                return "Username already exists. Please choose a different username.";
            }
        }
        
        if (!checkUserName(username)) {
            return "Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.";
        }
        
        if (!checkPasswordComplexity(password)) {
            return "Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.";
        }
        
        if (!checkCellPhoneNumber(cellNumber)) {
            return "Cell phone number incorrectly formatted or does not contain international code.";
        }
        
        registeredUsers.add(new User(firstName, lastName, username, password, cellNumber));
        return "User successfully registered! You can now log in.";
    }
    
    // METHOD 5: loginUser
    // Returns true if the given username and password match a registered user.
    public boolean loginUser(String username, String password) {
        for (User user : registeredUsers) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                return true;
            }
        }
        return false;
    }
    
    // METHOD 6: returnLoginStatus
    // Returns a welcome message if login is successful, otherwise an error message.
    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            for (User user : registeredUsers) {
                if (user.getUsername().equals(username)) {
                    return "Welcome " + user.getFirstName() + " " + user.getLastName() + ", it is great to see you again.";
                }
            }
            return "Login successful, but could not retrieve your name.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
    
    // Extra helper methods for testing (not required by POE but useful)
    public int getUserCount() {
        return registeredUsers.size();
    }
    
    public void clearUsers() {
        registeredUsers.clear();
    }
}