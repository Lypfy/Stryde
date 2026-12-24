package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.UserDAO;
import stryde.enums.user.UpdateProfileResult;
import stryde.enums.user.PasswordResult;
import stryde.model.User;
import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class UpdateProfileServiceTest {
    private ProfileDAO dao;
    private UserService service;

    @Before
    public void setUp() throws ReflectiveOperationException {
        dao = new ProfileDAO();
        service = new UserService();
        // Replace the DAO only in tests so no real database is accessed.
        Field daoField = UserService.class.getDeclaredField("userDAO");
        daoField.setAccessible(true);
        daoField.set(service, dao);
    }

    @Test
    public void trimsValuesAndPassesNameAndPhoneInCorrectOrder() {
        assertEquals(UpdateProfileResult.SUCCESS,
                service.updateProfile(7L, "  Nguyễn Văn An  ", " 0912345678 "));
        assertEquals(Long.valueOf(7), dao.updatedId);
        assertEquals("Nguyễn Văn An", dao.updatedName);
        assertEquals("0912345678", dao.updatedPhone);
        assertEquals(1, dao.updates);
    }

    @Test
    public void missingIdDoesNotReadOrWriteDatabase() {
        assertEquals("USER_NOT_FOUND", service.updateProfile(null, "An", "0912345678").name());
        assertEquals(0, dao.lookups);
        assertEquals(0, dao.updates);
    }

    @Test
    public void missingUserDoesNotUpdate() {
        dao.user = null;
        assertEquals("USER_NOT_FOUND", service.updateProfile(7L, "An", "0912345678").name());
        assertEquals(0, dao.updates);
    }

    @Test
    public void inactiveUserDoesNotUpdate() {
        dao.user.setActive(false);
        assertEquals(UpdateProfileResult.USER_NOT_FOUND, service.updateProfile(7L, "An", "0912345678"));
        assertEquals(0, dao.updates);
    }

    @Test
    public void rejectsMissingBlankAndOverlongName() {
        for (String name : new String[]{null, "", "   ", "a".repeat(256)}) {
            assertEquals("FULLNAME_INVALID", service.updateProfile(7L, name, "0912345678").name());
        }
        assertEquals(0, dao.updates);
    }

    @Test
    public void rejectsMissingInvalidAndOutOfRangePhone() {
        for (String phone : new String[]{null, "", "   ", "1234567", "1".repeat(16), "09123abc89", "0912 345678"}) {
            assertEquals(UpdateProfileResult.PHONE_INVALID, service.updateProfile(7L, "An", phone));
        }
        assertEquals(0, dao.updates);
    }

    @Test
    public void acceptsBoundaryPhoneLengths() {
        assertEquals(UpdateProfileResult.SUCCESS, service.updateProfile(7L, "An", "12345678"));
        assertEquals(UpdateProfileResult.SUCCESS, service.updateProfile(7L, "An", "1".repeat(15)));
    }

    @Test
    public void acceptsNameAtStorageLimit() {
        assertEquals(UpdateProfileResult.SUCCESS, service.updateProfile(7L, "a".repeat(255), "0912345678"));
    }

    @Test
    public void registrationAndProfileShareNameRules() {
        for (String name : new String[]{null, "", "   ", "a".repeat(256)}) {
            User user = registration(name, "0912345678", "12345678");
            assertTrue(service.validate(user).containsKey("fullName"));
            assertEquals(UpdateProfileResult.FULLNAME_INVALID,
                    service.updateProfile(7L, name, "0912345678"));
        }
        User user = registration("  " + "a".repeat(255) + "  ", "0912345678", "12345678");
        assertTrue(service.validate(user).isEmpty());
        assertEquals(255, user.getFullName().length());
        assertEquals(UpdateProfileResult.SUCCESS,
                service.updateProfile(7L, user.getFullName(), user.getPhone()));
    }

    @Test
    public void registrationAndProfileSharePhoneRules() {
        for (String phone : new String[]{null, "", "   ", "1234567", "1".repeat(16), "09123abc89", "0912 345678", "１２３４５６７８"}) {
            assertTrue(service.validate(registration("An", phone, "12345678")).containsKey("phone"));
            assertEquals(UpdateProfileResult.PHONE_INVALID, service.updateProfile(7L, "An", phone));
        }
        for (String phone : new String[]{" 12345678 ", " " + "1".repeat(15) + " "}) {
            User user = registration(" An ", phone, "12345678");
            assertTrue(service.validate(user).isEmpty());
            assertEquals(phone.trim(), user.getPhone());
            assertEquals("An", user.getFullName());
            assertEquals(UpdateProfileResult.SUCCESS, service.updateProfile(7L, "An", phone));
            assertEquals(user.getPhone(), dao.updatedPhone);
        }
    }

    @Test
    public void registrationAndResetSharePasswordRulesWithoutTrimming() {
        for (String password : new String[]{null, "", "1234567", "a".repeat(65)}) {
            Map<String, String> errors = service.validate(registration("An", "0912345678", password));
            assertTrue(errors.containsKey("password"));
            assertNotEquals(PasswordResult.SUCCESS, service.isValidPassword(password));
            assertFalse(service.updatePassword("user@example.com", password));
        }
        assertEquals(0, dao.passwordUpdates);
        for (String password : new String[]{" 123456 ", "a".repeat(64)}) {
            User user = registration("An", "0912345678", password);
            assertTrue(service.validate(user).isEmpty());
            assertEquals(password, user.getPassword());
            assertEquals(PasswordResult.SUCCESS, service.isValidPassword(password));
            assertTrue(service.updatePassword(user.getEmail(), password));
            assertEquals(password, dao.updatedPassword);
        }
    }

    private User registration(String fullName, String phone, String password) {
        return new User(fullName, "user@example.com", password, phone);
    }

    @Test
    public void failedUpdateDoesNotReturnSuccess() {
        dao.updateSucceeds = false;
        assertEquals(UpdateProfileResult.FAILED, service.updateProfile(7L, "An", "0912345678"));
    }

    private static class ProfileDAO extends UserDAO {
        User user = new User();
        int lookups;
        int updates;
        boolean updateSucceeds = true;
        Long updatedId;
        String updatedName;
        String updatedPhone;
        int passwordUpdates;
        String updatedPassword;

        @Override
        public boolean existEmail(String email) {
            return false;
        }

        @Override
        public boolean updatePassword(String email, String password) {
            passwordUpdates++;
            updatedPassword = password;
            return true;
        }

        @Override
        public User getUserById(Long userId) {
            lookups++;
            return user;
        }

        @Override
        public boolean updateProfile(Long userId, String fullName, String phone) {
            updates++;
            updatedId = userId;
            updatedName = fullName;
            updatedPhone = phone;
            return updateSucceeds;
        }
    }
}
