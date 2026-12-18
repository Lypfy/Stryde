package stryde.service;

import org.junit.Before;
import org.junit.Test;
import org.mindrot.jbcrypt.BCrypt;
import stryde.enums.user.PasswordResult;
import stryde.model.User;

import static org.junit.Assert.*;

public class UserServiceTest {
    private TestUserService service;

    @Before
    public void setUp() {
        service = new TestUserService();
    }

    @Test
    public void validChangePersistsPasswordWithOneUserLookup() {
        assertEquals(PasswordResult.SUCCESS, change("old-password", "new-password", "new-password"));
        assertEquals(1, service.lookups);
        assertEquals(1, service.updates);
        assertEquals("user@example.com", service.updatedEmail);
        assertEquals("new-password", service.updatedPassword);
    }

    @Test
    public void missingUserDoesNotUpdatePassword() {
        service.user = null;
        assertRejected("USER_NOT_FOUND", "old-password", "new-password", "new-password");
    }

    @Test
    public void nullUserIdDoesNotUpdatePassword() {
        assertEquals("USER_NOT_FOUND",
                service.changePassword("old-password", "new-password", "new-password", (Long) null).name());
        assertEquals(0, service.updates);
    }

    @Test
    public void missingFieldsDoNotThrowOrUpdatePassword() {
        String[][] values = {
                {null, "new-password", "new-password"},
                {"", "new-password", "new-password"},
                {"old-password", null, "new-password"},
                {"old-password", "", "new-password"},
                {"old-password", "new-password", null},
                {"old-password", "new-password", ""}
        };
        for (String[] value : values) {
            assertRejected("MISSING_FIELDS", value[0], value[1], value[2]);
        }
    }

    @Test
    public void wrongCurrentPasswordDoesNotUpdate() {
        assertRejected("CURRENTPASSWORD_WRONG", "wrong", "new-password", "new-password");
    }

    @Test
    public void mismatchedConfirmationDoesNotUpdate() {
        assertRejected("CONFIRMPASSWORD_WRONG", "old-password", "new-password", "different");
    }

    @Test
    public void shortPasswordDoesNotUpdate() {
        assertRejected("TOO_SHORT", "old-password", "1234567", "1234567");
    }

    @Test
    public void longPasswordDoesNotUpdate() {
        assertRejected("TOO_LONG", "old-password", "a".repeat(65), "a".repeat(65));
    }

    @Test
    public void boundaryLengthsAreAcceptedWithoutTrimming() {
        assertEquals(PasswordResult.SUCCESS, change("old-password", " 123456 ", " 123456 "));
        assertEquals(" 123456 ", service.updatedPassword);
        assertEquals(PasswordResult.SUCCESS, change("old-password", "a".repeat(64), "a".repeat(64)));
    }

    @Test
    public void failedDatabaseUpdateIsNotReportedAsSuccess() {
        service.updateSucceeds = false;
        assertEquals("UPDATE_FAILED", change("old-password", "new-password", "new-password").name());
        assertEquals(1, service.updates);
    }

    private PasswordResult change(String current, String password, String confirmation) {
        return service.changePassword(current, password, confirmation, 1L);
    }

    private void assertRejected(String result, String current, String password, String confirmation) {
        assertEquals(result, change(current, password, confirmation).name());
        assertEquals(0, service.updates);
    }

    private static class TestUserService extends UserService {
        User user = new User("Test User", "user@example.com",
                BCrypt.hashpw("old-password", BCrypt.gensalt(4)), "0123456789");
        int lookups;
        int updates;
        boolean updateSucceeds = true;
        String updatedEmail;
        String updatedPassword;

        @Override
        public User getUserById(Long userId) {
            lookups++;
            return userId == null ? null : user;
        }

        @Override
        public boolean updatePassword(String email, String password) {
            updates++;
            updatedEmail = email;
            updatedPassword = password;
            return updateSucceeds;
        }
    }
}
