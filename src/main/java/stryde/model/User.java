package stryde.model;

public class User {
    private String userId ;
    private String email ;
    private String password ;
    private String fullname ;
    private String phone ;
    private String Role ;

    public User(){}

    public User(String userId, String email, String password, String fullname, String phone, String role) {
        this.userId = userId;
        this.email = email;
        this.password = password;
        this.fullname = fullname;
        this.phone = phone;
        Role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getFullname() {
        return fullname;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return Role;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setRole(String role) {
        Role = role;
    }
}
