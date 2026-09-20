/**
 * User.java
 * Demonstrates: ENCAPSULATION
 * Encapsulates registered user credentials, profile information, and saved address.
 */
public class User {
    private int userId;
    private String name;
    private String email;
    private String phone;
    private Address defaultAddress;

    public User(int userId, String name, String email, String phone, Address defaultAddress) {
        this.userId = userId;
        this.name = name != null ? name.trim() : "";
        this.email = email != null ? email.trim() : "";
        this.phone = phone != null ? phone.trim() : "";
        this.defaultAddress = defaultAddress;
    }

    public User(int userId, String name, String email, String phone) {
        this(userId, name, email, phone, null);
    }

    // --- Encapsulation: Getters and Setters ---

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : "";
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : "";
    }

    public Address getDefaultAddress() {
        return defaultAddress;
    }

    public void setDefaultAddress(Address defaultAddress) {
        this.defaultAddress = defaultAddress;
    }

    @Override
    public String toString() {
        return String.format("User #%d: %s (%s, %s)", userId, name, email, phone);
    }
}
