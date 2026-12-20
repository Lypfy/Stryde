package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.AddressDAO;
import stryde.model.Address;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class AddressServiceTest {
    private AddressService service;
    private TestDAO dao;

    @Before
    public void setUp() throws Exception {
        service = new AddressService();
        dao = new TestDAO();
        Field field = AddressService.class.getDeclaredField("addressDAO");
        field.setAccessible(true);
        field.set(service, dao);
    }

    @Test
    public void validatesAndTrimsAllAddressFields() {
        Address address = address("  12 Võ Văn Ngân  ", "  Thủ Đức  ", "  Hồ Chí Minh  ");
        assertNull(service.validate(address));
        assertEquals("12 Võ Văn Ngân", address.getStreet());
        assertEquals("Thủ Đức", address.getDistrict());
        assertEquals("Hồ Chí Minh", address.getCity());
    }

    @Test
    public void rejectsMissingAndOverlongFieldsWithoutSaving() {
        assertNotNull(service.validate(null));
        for (String invalid : new String[]{null, "", "   ", "a".repeat(256)}) {
            assertFalse(service.insert(7L, address(invalid, "District", "City")));
            assertFalse(service.insert(7L, address("Street", invalid, "City")));
            assertFalse(service.insert(7L, address("Street", "District", invalid)));
        }
        assertEquals(0, dao.saves);
    }

    @Test
    public void insertIgnoresSubmittedIdAndUsesSessionOwner() {
        Address address = address("Street", "District", "City");
        address.setAddressId(999L);
        assertTrue(service.insert(7L, address));
        assertNull(dao.saved.getAddressId());
        assertEquals(Long.valueOf(7), dao.owner);
    }

    @Test
    public void updateRequiresValidIdAndKeepsDaoFailure() {
        Address address = address("Street", "District", "City");
        assertFalse(service.update(7L, address));
        address.setAddressId(2L);
        dao.succeeds = false;
        assertFalse(service.update(7L, address));
        assertEquals(1, dao.saves);
    }

    @Test
    public void invalidUserAndAddressIdsNeverReachDao() {
        for (Long id : new Long[]{null, 0L, -1L}) {
            assertFalse(service.insert(id, address("Street", "District", "City")));
            assertFalse(service.delete(7L, id));
            assertFalse(service.setDefault(7L, id));
        }
        assertEquals(0, dao.saves + dao.changes);
    }

    @Test
    public void acceptsStorageBoundaryAndScopesListAndEditToOwner() {
        Address address = address("a".repeat(255), "District", "City");
        address.setAddressId(2L);
        dao.addresses = List.of(address);
        assertNull(service.validate(address));
        assertEquals(address, service.getAddressById(7L, 2L));
        assertEquals(Long.valueOf(7), dao.owner);
        assertNull(service.getAddressById(7L, 3L));
        assertTrue(service.delete(7L, 2L));
        assertTrue(service.setDefault(7L, 2L));
    }

    private Address address(String street, String district, String city) {
        Address address = new Address();
        address.setStreet(street);
        address.setDistrict(district);
        address.setCity(city);
        return address;
    }

    private static class TestDAO extends AddressDAO {
        int saves;
        int changes;
        Long owner;
        Address saved;
        boolean succeeds = true;
        List<Address> addresses = List.of();

        @Override public List<Address> getListAddresses(Long userId) {
            owner = userId;
            return addresses;
        }
        @Override public boolean save(Long userId, Address address) {
            saves++;
            owner = userId;
            saved = address;
            return succeeds;
        }
        @Override public boolean delete(Long userId, Long addressId) {
            changes++;
            owner = userId;
            return succeeds;
        }
        @Override public boolean setDefault(Long userId, Long addressId) {
            changes++;
            owner = userId;
            return succeeds;
        }
    }
}
