package stryde.enums.user;

public enum PasswordResult {
    // login
    SUCCESS,
    TOO_LONG,
    TOO_SHORT,

    // changePassword
    CURRENTPASSWORD_WRONG,
    CONFIRMPASSWORD_WRONG,
    MISSING_FIELDS,
    USER_NOT_FOUND,
    UPDATE_FAILED
}
