package chatapp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    @Test
    public void testCheckUserName_Valid() {
        Login login = new Login();
        assertTrue(login.checkUserName("ab_c"));
    }

    @Test
    public void testCheckUserName_Invalid() {
        Login login = new Login();
        assertFalse(login.checkUserName("abcdef"));
    }

    @Test
    public void testCheckPasswordComplexity_Valid() {
        Login login = new Login();
        assertTrue(login.checkPasswordComplexity("Test@123"));
    }

    @Test
    public void testCheckPasswordComplexity_Invalid() {
        Login login = new Login();
        assertFalse(login.checkPasswordComplexity("password"));
    }

    @Test
    public void testCheckCellPhoneNumber_Valid() {
        Login login = new Login();
        assertTrue(login.checkCellPhoneNumber("+2783123456"));
    }

    @Test
    public void testCheckCellPhoneNumber_Invalid() {
        Login login = new Login();
        assertFalse(login.checkCellPhoneNumber("083"));
    }

    @Test
    public void testRegisterUser_Success() {
        Login login = new Login("ab_c", "Test@123", "John", "Doe", "+2783123456");
        assertEquals("User registered successfully.", login.registerUser());
    }

    @Test
    public void testReturnLoginStatus_Success() {
        Login login = new Login("ab_c", "Test@123", "John", "Doe", "+2783123456");
        assertEquals("Welcome John Doe, it is great to see you again.", login.returnLoginStatus("ab_c", "Test@123"));
    }

    @Test
    public void testReturnLoginStatus_Failure() {
        Login login = new Login("ab_c", "Test@123", "John", "Doe", "+2783123456");
        assertEquals("Username or password incorrect, please try again.", login.returnLoginStatus("wrong", "1234"));
    }
}


