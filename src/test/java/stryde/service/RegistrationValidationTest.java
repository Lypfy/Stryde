package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.UserDAO;
import stryde.model.User;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class RegistrationValidationTest {
    private UserService service;
    private EmailDAO dao;

    @Before
    public void setUp() throws Exception {
        service = new UserService();
        dao = new EmailDAO();
        Field field = UserService.class.getDeclaredField("userDAO");
        field.setAccessible(true);
        field.set(service, dao);
    }

    @Test
    public void missingEmailIsRejectedBeforeDatabaseLookup() {
        for (String email : new String[]{null, "", "   "}) {
            assertTrue(service.validate(user(email)).containsKey("email"));
        }
        assertEquals(0, dao.lookups);
    }

    @Test
    public void malformedEmailIsRejectedBeforeDatabaseLookup() {
        for (String email : new String[]{"not-an-email", "a@", "@example.com", "a@localhost",
                "a b@example.com", "a@@example.com", "a@-example.com", "a@example..com",
                ".a@example.com", "a..b@example.com"}) {
            assertTrue(email, service.validate(user(email)).containsKey("email"));
        }
        assertEquals(0, dao.lookups);
    }

    @Test
    public void validEmailVariantsAreAccepted() {
        for (String email : new String[]{"user@example.com", "user+tag@example.com",
                "first.last@sub.example.com", "o'connor@example.com"}) {
            assertFalse(email, service.validate(user(email)).containsKey("email"));
        }
    }

    @Test
    public void emailIsTrimmedBeforeLookupAndPersistence() {
        User user = user("  user@example.com  ");
        assertFalse(service.validate(user).containsKey("email"));
        assertEquals("user@example.com", user.getEmail());
        assertEquals("user@example.com", dao.checkedEmail);
    }

    @Test
    public void duplicateEmailStillRejected() {
        dao.exists = true;
        assertEquals("This email is already registered!", service.validate(user("user@example.com")).get("email"));
    }

    private User user(String email) {
        return new User("Test User", email, "LocalTest-2026!", "0912345678");
    }

    private static class EmailDAO extends UserDAO {
        boolean exists;
        int lookups;
        String checkedEmail;

        @Override
        public boolean existEmail(String email) {
            lookups++;
            checkedEmail = email;
            return exists;
        }
    }
}
