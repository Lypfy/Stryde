package stryde.service;

import stryde.dao.AddressDAO;
import stryde.model.Address;

import java.util.List;

public class AddressService {
    private final AddressDAO addressDAO = new AddressDAO();

    public String validate(Address address) {
        if (address == null) return "Please fill in all address fields.";

        address.setStreet(address.getStreet() == null ? "" : address.getStreet().trim());
        address.setDistrict(address.getDistrict() == null ? "" : address.getDistrict().trim());
        address.setCity(address.getCity() == null ? "" : address.getCity().trim());

        if (address.getStreet().isEmpty() || address.getDistrict().isEmpty() || address.getCity().isEmpty()) {
            return "Please fill in all address fields.";
        }
        if (address.getStreet().length() > 255 || address.getDistrict().length() > 255
                || address.getCity().length() > 255) {
            return "Each address field must not exceed 255 characters.";
        }
        return null;
    }

    public List<Address> getListAddresses(Long userId) {
        return validId(userId) ? addressDAO.getListAddresses(userId) : List.of();
    }

    public Address getAddressById(Long userId, Long addressId) {
        if (!validId(userId) || !validId(addressId)) return null;
        List<Address> addresses = getListAddresses(userId);
        if (addresses != null) {
            for (Address address : addresses) {
                if (addressId.equals(address.getAddressId())) return address;
            }
        }
        return null;
    }

    public boolean insert(Long userId, Address address) {
        if (!validId(userId) || validate(address) != null) return false;
        address.setAddressId(null);
        return addressDAO.save(userId, address);
    }

    public boolean update(Long userId, Address address) {
        if (!validId(userId) || validate(address) != null || !validId(address.getAddressId())) return false;
        return addressDAO.save(userId, address);
    }

    public boolean delete(Long userId, Long addressId) {
        return validId(userId) && validId(addressId) && addressDAO.delete(userId, addressId);
    }

    public boolean setDefault(Long userId, Long addressId) {
        return validId(userId) && validId(addressId) && addressDAO.setDefault(userId, addressId);
    }

    private boolean validId(Long id) {
        return id != null && id > 0;
    }
}
