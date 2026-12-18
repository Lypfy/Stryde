package stryde.dao;

import jakarta.persistence.*;
import stryde.model.User;
import stryde.util.DBUtil;

public class UserDAO {
    public boolean insert(User user) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();
        try {
            trans.begin();
            em.persist(user);
            trans.commit();
        }
        catch(Exception e) {
            System.out.println(e);
            trans.rollback();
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
        catch (NoResultException e ) {
            System.out.println(e);
        }
        finally {
            em.close();
        }
        return user != null;
    }


    public User login(String email, String password) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        String qString = "SELECT u FROM User u "
                + "WHERE u.email = :email "
                + "AND u.password = :password";
        TypedQuery<User> q = em.createQuery(qString, User.class);
        q.setParameter("email", email);
        q.setParameter("password", password);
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

    public boolean updatePassword(String email, String password) {
        EntityManager em = DBUtil.getEmFactory().createEntityManager();
        EntityTransaction trans = em.getTransaction();

        try {
            trans.begin();

            String qString = "UPDATE User u SET u.password = :password "
                    + "WHERE u.email = :email";

            Query q = em.createQuery(qString);
            q.setParameter("password", password);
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
}
