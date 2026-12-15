package stryde.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
public class Address implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int addressId;
    private String address;
    private String city;
    private String district;
    private boolean isDefault;

    @ManyToOne
    private User user;

    public Address (){}

    public Address(int addressId, String address, String city, String district, boolean isDefault) {
        this.addressId = addressId;
        this.address = address;
        this.city = city;
        this.district = district;
        this.isDefault = isDefault;
    }

    public int getAddressId() {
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

    public void setAddressId(int addressId) {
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
