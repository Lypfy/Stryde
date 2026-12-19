package stryde.dao;

import jakarta.persistence.*;
import stryde.model.User;
import stryde.util.DBUtil;
import org.mindrot.jbcrypt.BCrypt;
import java.util.List;
public class UserDAO {
    public boolean insert(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            String salt = BCrypt.gensalt(12);
            String hashedPassword = BCrypt.hashpw(user.getPassword(), salt);
            user.setPassword(hashedPassword);
            trans.begin();
            em.persist(user);
            trans.commit();
        }
        catch(Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        }
        finally {
            em.close();
        }
        return true;
    }

    public boolean existEmail(String email) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT u FROM User u " + "WHERE u.email = :email";
        TypedQuery<User> q = em.createQuery(qString, User.class);
        q.setParameter("email", email);
        User user = null;
        try {
            user = q.getSingleResult();
        }
        catch (Exception e ) {
            System.out.println(e);
            return false;
        }
        finally {
            em.close();
        }
        return user != null;
    }


    public User login(String email, String password) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT u FROM User u "
                + "WHERE u.email = :email ";
        TypedQuery<User> q = em.createQuery(qString, User.class);
        q.setParameter("email", email);

        User user = null;
        try {
            user = q.getSingleResult();
            return BCrypt.checkpw(password, user.getPassword())
                ? user : null;
        }
        catch (Exception e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
    }

    public boolean updatePassword(String email, String password) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String qString = "UPDATE User u SET u.password = :password "
                    + "WHERE u.email = :email";

            Query q = em.createQuery(qString);
            q.setParameter("password", BCrypt.hashpw(password, BCrypt.gensalt(12)));
            q.setParameter("email", email);

            int count = q.executeUpdate();
            
            trans.commit();
            return count > 0;
        } catch (Exception e) {
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        } finally {
            em.close();
        }
    }

    public User getUserById(Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT u FROM User u " + "WHERE u.userId = :userId ";
        TypedQuery<User> q = em.createQuery(qString, User.class);
        q.setParameter("userId", userId);
        User user = null;
        try {
            user = q.getSingleResult();
        }
        catch (NoResultException e) {
            System.out.println(e);
            return null;
        }
        finally {
            em.close();
        }
        return user;
    }

    public boolean updateProfile(Long userId, String fullName, String phone) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            String qString = "UPDATE User u SET u.fullName = :fullName, u.phone = :phone "
                    + "WHERE u.userId = :userId";
            Query q = em.createQuery(qString);
            q.setParameter("fullName", fullName);
            q.setParameter("phone", phone);
            q.setParameter("userId", userId);

            int count = q.executeUpdate();
            trans.commit();
            return count > 0;
        }
        catch(Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        }
        finally {
            em.close();
        }
    }

    public List<User> getListUsers() {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();

        try {
            String qString = "SELECT u FROM User u ORDER BY u.userId";
            TypedQuery<User> q = em.createQuery(qString, User.class);

            return q.getResultList();
        } catch (Exception e) {
            System.out.println(e);
            return null;
        } finally {
            em.close();
        }
    }

    public boolean lockAccount(Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            String qString = "UPDATE User u SET u.active = false "
                    + "WHERE u.userId = :userId AND u.active = true";
            Query q = em.createQuery(qString);
            q.setParameter("userId", userId);

            int count = q.executeUpdate();
            trans.commit();
            return count > 0;
        }
        catch(Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        }
        finally {
            em.close();
        }
    }

    public boolean unlockAccount(Long userId) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();
            String qString = "UPDATE User u SET u.active = true "
                    + "WHERE u.userId = :userId AND u.active = false";
            Query q = em.createQuery(qString);
            q.setParameter("userId", userId);

            int count = q.executeUpdate();
            trans.commit();
            return count > 0;
        }
        catch(Exception e) {
            System.out.println(e);
            if (trans.isActive()) {
                trans.rollback();
            }
            return false;
        }
        finally {
            em.close();
        }
    }
}
