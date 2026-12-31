package stryde.dao;

import jakarta.persistence.*;
import stryde.model.Address;
import stryde.model.User;
import stryde.util.DBUtil;

import java.util.List;

public class AddressDAO {
    public List<Address> getListAddresses(Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        try {
            return getAddresses(em, userId);
        }
        catch (Exception e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public boolean save(Long userId, Address submitted) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null || !user.isActive()) {
                trans.rollback();
                return false;
            }

            List<Address> addresses = getAddresses(em, userId);
            Address address;
            if (submitted.getAddressId() == null) {
                address = new Address();
                address.setUser(user);
                addresses.add(address);
            }
            else {
                address = findAddress(addresses, submitted.getAddressId());
                if (address == null) {
                    trans.rollback();
                    return false;
                }
            }
            address.setStreet(submitted.getStreet());
            address.setDistrict(submitted.getDistrict());
            address.setCity(submitted.getCity());
            updateDefault(addresses, Boolean.TRUE.equals(submitted.getIsDefault()) ? address : null);
            if (submitted.getAddressId() == null) em.persist(address);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean delete(Long userId, Long addressId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null || !user.isActive()) {
                trans.rollback();
                return false;
            }

            List<Address> addresses = getAddresses(em, userId);
            Address address = findAddress(addresses, addressId);
            if (address == null) {
                trans.rollback();
                return false;
            }
            em.remove(address);
            addresses.remove(address);
            updateDefault(addresses, null);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean setDefault(Long userId, Long addressId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            User user = em.find(User.class, userId, LockModeType.PESSIMISTIC_WRITE);
            if (user == null || !user.isActive()) {
                trans.rollback();
                return false;
            }

            List<Address> addresses = getAddresses(em, userId);
            Address address = findAddress(addresses, addressId);
            if (address == null) {
                trans.rollback();
                return false;
            }
            updateDefault(addresses, address);
            trans.commit();
            return true;
        }
        catch (Exception e) {
            System.out.println(e);
            if (trans.isActive()) trans.rollback();
            return false;
        }
        finally {
            em.close();
        }
    }

    private List<Address> getAddresses(EntityManager em, Long userId) {
        String qString = "SELECT a FROM Address a WHERE a.user.userId = :userId "
                + "AND a.user.active = true ORDER BY a.addressId";
        TypedQuery<Address> query = em.createQuery(qString, Address.class);
        query.setParameter("userId", userId);
        return query.getResultList();
    }

    private Address findAddress(List<Address> addresses, Long addressId) {
        for (Address address : addresses) {
            if (addressId.equals(address.getAddressId())) return address;
        }
        return null;
    }

    private void updateDefault(List<Address> addresses, Address selected) {
        if (addresses.isEmpty()) return;
        if (selected == null) {
            for (Address address : addresses) {
                if (Boolean.TRUE.equals(address.getIsDefault())) {
                    selected = address;
                    break;
                }
            }
        }
        if (selected == null) selected = addresses.get(0);
        for (Address address : addresses) address.setIsDefault(address == selected);
    }
}
