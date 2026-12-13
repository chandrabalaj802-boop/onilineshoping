public class Address {
    private String fullName;
    private String doorNumber;
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String phone;

    public Address(String fullName, String doorNumber, String street,
                   String city, String state, String pincode, String phone) {
        this.fullName = fullName;
        this.doorNumber = doorNumber;
        this.street = street;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.phone = phone;
    }

    public String getFullName() { return fullName; }
    public String getDoorNumber() { return doorNumber; }
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getPincode() { return pincode; }
    public String getPhone() { return phone; }

    public boolean isValid() {
        return fullName != null && !fullName.isBlank()
            && doorNumber != null && !doorNumber.isBlank()
            && street != null && !street.isBlank()
            && city != null && !city.isBlank()
            && state != null && !state.isBlank()
            && pincode != null && pincode.matches("\\d{6}")
            && phone != null && phone.matches("[6-9]\\d{9}");
    }

    public String getSingleLine() {
        return fullName + ", " + doorNumber + ", " + street + ", " +
                city + ", " + state + " - " + pincode + " | Phone: " + phone;
    }

    @Override
    public String toString() {
        return fullName + ", " + doorNumber + ", " + street + ", " +
                city + ", " + state + " - " + pincode + " | Phone: " + phone;
    }
}