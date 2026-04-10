import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginTest {
    
    private Login login;
    
    @Before
    public void setUp() {
        login = new Login();
        login.clearUsers(); // start with an empty user list before each test
    }
    
    // ---------- checkUserName tests ----------
    @Test
    public void testCheckUserName_Valid() {
        assertTrue(login.checkUserName("kyl_1"));   // has underscore, length 5
        assertTrue(login.checkUserName("a_b"));     // length 3, has underscore
    }
    
    @Test
    public void testCheckUserName_Invalid() {
        assertFalse(login.checkUserName("kyle!!!!!!!")); // no underscore, too long
        assertFalse(login.checkUserName("kyle"));        // no underscore
        assertFalse(login.checkUserName("toolong_here")); // has underscore but length >5
        assertFalse(login.checkUserName(""));             // empty
        assertFalse(login.checkUserName(null));           // null
    }
    
    // ---------- checkPasswordComplexity tests ----------
    @Test
    public void testCheckPasswordComplexity_Valid() {
        assertTrue(login.checkPasswordComplexity("Ch&sec@ke99!"));
        assertTrue(login.checkPasswordComplexity("Pass123!"));
        assertTrue(login.checkPasswordComplexity("A1b2C3d4$"));
    }
    
    @Test
    public void testCheckPasswordComplexity_Invalid() {
        assertFalse(login.checkPasswordComplexity("password"));     // no caps, no digit, no special
        assertFalse(login.checkPasswordComplexity("Password!"));     // has uppercase, special, but no digit
        assertFalse(login.checkPasswordComplexity("Password1"));     // has uppercase, digit, but no special
        assertFalse(login.checkPasswordComplexity("short1!"));       // length 7
        assertFalse(login.checkPasswordComplexity("pass123!"));      // no uppercase
    }
    
    // ---------- checkCellPhoneNumber tests ----------
    @Test
    public void testCheckCellPhoneNumber_Valid() {
        assertTrue(login.checkCellPhoneNumber("+27831234567"));
        assertTrue(login.checkCellPhoneNumber("+27761234567"));
    }
    
    @Test
    public void testCheckCellPhoneNumber_Invalid() {
        assertFalse(login.checkCellPhoneNumber("0831234567"));    // missing +27
        assertFalse(login.checkCellPhoneNumber("+271234567"));     // only 8 digits after +27
        assertFalse(login.checkCellPhoneNumber("+278312345678"));  // 10 digits after +27
        assertFalse(login.checkCellPhoneNumber("+2712345678"));     // 8 digits after +27
        assertFalse(login.checkCellPhoneNumber("+271234567a"));     // contains letter
        assertFalse(login.checkCellPhoneNumber(null));
    }
    
    // ---------- registerUser integration tests ----------
    @Test
    public void testRegisterUser_Success() {
        String result = login.registerUser("Dylan", "Gorrah", "dyl_1", "Valid123!", "+27831234567");
        assertEquals("User successfully registered! You can now log in.", result);
        assertEquals(1, login.getUserCount());
    }
    
    @Test
    public void testRegisterUser_InvalidUsername() {
        String result = login.registerUser("John", "Doe", "badusername", "Valid123!", "+27831234567");
        assertEquals("Username is not correctly formatted; please ensure that your username contains an underscore and is no more than five characters in length.", result);
        assertEquals(0, login.getUserCount());
    }
    
    @Test
    public void testRegisterUser_InvalidPassword() {
        String result = login.registerUser("Jane", "Smith", "j_s", "weak", "+27831234567");
        assertEquals("Password is not correctly formatted; please ensure that the password contains at least eight characters, a capital letter, a number, and a special character.", result);
        assertEquals(0, login.getUserCount());
    }
    
    @Test
    public void testRegisterUser_InvalidCell() {
        String result = login.registerUser("Alice", "Brown", "a_b", "Valid123!", "0831234567");
        assertEquals("Cell phone number incorrectly formatted or does not contain international code.", result);
        assertEquals(0, login.getUserCount());
    }
    
    @Test
    public void testRegisterUser_DuplicateUsername() {
        login.registerUser("First", "One", "user_1", "Valid123!", "+27831234567");
        String result = login.registerUser("Second", "Two", "user_1", "Another456!", "+27769876543");
        assertEquals("Username already exists. Please choose a different username.", result);
        assertEquals(1, login.getUserCount());
    }
    
    // ---------- loginUser & returnLoginStatus tests ----------
    @Test
    public void testLoginUser_CorrectCredentials() {
        login.registerUser("Test", "User", "t_u", "Pass123!", "+27831234567");
        assertTrue(login.loginUser("t_u", "Pass123!"));
    }
    
    @Test
    public void testLoginUser_WrongPassword() {
        login.registerUser("Test", "User", "t_u", "Pass123!", "+27831234567");
        assertFalse(login.loginUser("t_u", "wrongpass"));
    }
    
    @Test
    public void testLoginUser_UnknownUsername() {
        login.registerUser("Test", "User", "t_u", "Pass123!", "+27831234567");
        assertFalse(login.loginUser("unknown", "anything"));
    }
    
    @Test
    public void testReturnLoginStatus_Success() {
        login.registerUser("Dylan", "Gorrah", "d_g", "Hello123!", "+27831234567");
        String message = login.returnLoginStatus("d_g", "Hello123!");
        assertEquals("Welcome Dylan Gorrah, it is great to see you again.", message);
    }
    
    @Test
    public void testReturnLoginStatus_Failure() {
        login.registerUser("Dylan", "Gorrah", "d_g", "Hello123!", "+27831234567");
        String message = login.returnLoginStatus("d_g", "wrong");
        assertEquals("Username or password incorrect, please try again.", message);
    }
}