package stryde.model;

public class Address {
    private String addressId;
    private String address;
    private String city;
    private String district;
    private boolean isDefault;

    public Address (){}

    public Address(String addressId, String address, String city, String district, boolean isDefault) {
        this.addressId = addressId;
        this.address = address;
        this.city = city;
        this.district = district;
        this.isDefault = isDefault;
    }

    public String getAddressId() {
        return addressId;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getDistrict() {
        return district;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setAddressId(String addressId) {
        this.addressId = addressId;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }
}
