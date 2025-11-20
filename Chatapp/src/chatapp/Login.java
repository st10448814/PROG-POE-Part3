package chatapp;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Login {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String cellNumber;

    public Login() {
        // Default constructor should NOT throw anything
    }

    // Constructor
    public Login(String username, String password, String firstName, String lastName, String cellNumber) {
        this.username = username;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.cellNumber = cellNumber;
    }

    // === Username check ===
    public boolean checkUserName(String username) {
        if (username == null) return false;
        username = username.trim();
        return username.contains("_") && username.length() <= 5;
    }

    // === Password check ===
    public boolean checkPasswordComplexity(String password) {
        if (password == null) return false;
        String regex = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*]).{8,}$";
        return password.matches(regex);
    }

    // === Cell number check (international + up to 10 digits) ===
    public boolean checkCellPhoneNumber(String number) {
        if (number == null) return false;
        // Allows + followed by up to 10 digits (international flexibility)
        String regex = "^\\+?[0-9]{7,10}$";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(number);
        return matcher.matches();
    }

    // === Registration ===
    public String registerUser() {
        if (!checkUserName(username)) {
            return "Username is not correctly formatted, please ensure that your username contains an underscore and is no more than 5 characters.";
        } else if (!checkPasswordComplexity(password)) {
            return "Password is not correctly formatted, please ensure that the password contains at least 8 characters, a capital letter, a number and a special character.";
        } else if (!checkCellPhoneNumber(cellNumber)) {
            return "Cell number is invalid. Please ensure it includes an international code and up to 10 digits.";
        } else {
            return "User registered successfully.";
        }
    }

    // === Login ===
    public boolean loginUser(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public String returnLoginStatus(String username, String password) {
        if (loginUser(username, password)) {
            return "Welcome " + firstName + " " + lastName + ", it is great to see you again.";
        } else {
            return "Username or password incorrect, please try again.";
        }
    }
}


