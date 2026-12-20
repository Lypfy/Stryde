package stryde.dao;

import jakarta.persistence.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import stryde.model.Address;
import stryde.model.User;
import stryde.util.DBUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class AddressDAOTest {
    private final User owner = new User();
    private final User other = new User();
    private final List<Address> stored = new ArrayList<>();
    private boolean active, committed, rolledBack, closed, failCommit, locked;
    private long nextId = 1;
    private AddressDAO dao;
    private Field factoryField;
    private EntityManagerFactory originalFactory;

    @Before
    public void setUp() throws Exception {
        owner.setUserId(7L);
        other.setUserId(8L);
        EntityTransaction transaction = proxy(EntityTransaction.class, (p, method, args) -> {
            switch (method.getName()) {
                case "begin": active = true; return null;
                case "isActive": return active;
                case "commit":
                    if (failCommit) throw new IllegalStateException("Database unavailable");
                    committed = true; active = false; return null;
                case "rollback": rolledBack = true; active = false; return null;
                default: return null;
            }
        });
        EntityManager manager = proxy(EntityManager.class, (p, method, args) -> {
            switch (method.getName()) {
                case "getTransaction": return transaction;
                case "find":
                    locked = args.length == 3 && args[2] == LockModeType.PESSIMISTIC_WRITE;
                    return Objects.equals(args[1], owner.getUserId()) ? owner : null;
                case "createQuery": return query();
                case "persist":
                    Address address = (Address) args[0];
                    if (address.getStreet() == null || address.getDistrict() == null
                            || address.getCity() == null || address.getIsDefault() == null) {
                        throw new IllegalStateException("Required address columns are missing at insert time");
                    }
                    address.setAddressId(nextId++);
                    stored.add(address);
                    return null;
                case "remove": stored.remove(args[0]); return null;
                case "close": closed = true; return null;
                default: return null;
            }
        });
        EntityManagerFactory factory = proxy(EntityManagerFactory.class, (p, method, args) ->
                method.getName().equals("createEntityManager") ? manager : null);
        factoryField = DBUtil.class.getDeclaredField("emf");
        factoryField.setAccessible(true);
        originalFactory = (EntityManagerFactory) factoryField.get(null);
        factoryField.set(null, factory);
        dao = new AddressDAO();
    }

    @After
    public void restoreFactory() throws Exception {
        if (factoryField != null && originalFactory != null) factoryField.set(null, originalFactory);
    }

    @Test
    public void firstInsertHasRequiredColumnsAndBecomesDefault() {
        assertTrue(dao.save(7L, submitted(null, false)));
        assertEquals(1, stored.size());
        assertTrue(stored.get(0).getIsDefault());
        assertSame(owner, stored.get(0).getUser());
        assertTrue(committed && closed && locked);
    }

    @Test
    public void savingDefaultAndEditingExistingAddressKeepOneDefault() {
        Address first = existing(owner, true);
        Address second = existing(owner, false);
        assertTrue(dao.save(7L, submitted(second.getAddressId(), true)));
        assertFalse(first.getIsDefault());
        assertTrue(second.getIsDefault());
        assertTrue(dao.save(7L, submitted(second.getAddressId(), false)));
        assertTrue(second.getIsDefault());
        assertEquals(2, stored.size());
    }

    @Test
    public void defaultSwitchDoesNotChangeOtherUsersAddresses() {
        Address first = existing(owner, true);
        Address second = existing(owner, false);
        Address foreign = existing(other, true);
        assertTrue(dao.setDefault(7L, second.getAddressId()));
        assertFalse(first.getIsDefault());
        assertTrue(second.getIsDefault());
        assertTrue(foreign.getIsDefault());
    }

    @Test
    public void foreignAddressCannotBeEditedDeletedOrSetDefault() {
        Address own = existing(owner, true);
        Address foreign = existing(other, true);
        assertFalse(dao.save(7L, submitted(foreign.getAddressId(), true)));
        assertFalse(dao.delete(7L, foreign.getAddressId()));
        assertFalse(dao.setDefault(7L, foreign.getAddressId()));
        assertTrue(own.getIsDefault());
        assertTrue(foreign.getIsDefault());
        assertEquals(2, stored.size());
        assertFalse(committed);
        assertTrue(rolledBack);
    }

    @Test
    public void deletingDefaultPromotesRemainingAddressAndAllowsEmptyList() {
        Address first = existing(owner, true);
        Address second = existing(owner, false);
        assertTrue(dao.delete(7L, first.getAddressId()));
        assertTrue(second.getIsDefault());
        assertTrue(dao.delete(7L, second.getAddressId()));
        assertTrue(stored.isEmpty());
    }

    @Test
    public void inactiveOwnerCannotWrite() {
        owner.setActive(false);
        assertFalse(dao.save(7L, submitted(null, false)));
        assertFalse(dao.delete(7L, 1L));
        assertFalse(dao.setDefault(7L, 1L));
        assertTrue(stored.isEmpty());
        assertFalse(committed);
    }

    @Test
    public void failedCommitRollsBackAndClosesManager() {
        Address address = existing(owner, true);
        failCommit = true;
        assertFalse(dao.setDefault(7L, address.getAddressId()));
        assertTrue(rolledBack && closed);
        assertFalse(committed);
    }

    private TypedQuery<Address> query() {
        Long[] userId = new Long[1];
        return proxy(TypedQuery.class, (p, method, args) -> {
            if (method.getName().equals("setParameter")) { userId[0] = (Long) args[1]; return p; }
            if (method.getName().equals("getResultList")) {
                List<Address> result = new ArrayList<>();
                for (Address address : stored) {
                    if (address.getUser().isActive() && address.getUser().getUserId().equals(userId[0])) result.add(address);
                }
                return result;
            }
            return null;
        });
    }

    private Address existing(User user, boolean isDefault) {
        Address address = submitted(nextId++, isDefault);
        address.setUser(user);
        stored.add(address);
        return address;
    }

    private Address submitted(Long id, boolean isDefault) {
        Address address = new Address();
        address.setAddressId(id);
        address.setStreet("Street");
        address.setDistrict("District");
        address.setCity("City");
        address.setIsDefault(isDefault);
        return address;
    }

    @SuppressWarnings("unchecked")
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, handler);
    }
}
