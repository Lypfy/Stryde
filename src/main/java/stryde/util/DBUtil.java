package stryde.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class DBUtil {
    private static EntityManagerFactory emf = Persistence.createEntityManagerFactory("strydePU");
    public static EntityManagerFactory getEmFactory() {
        return emf;
    }
}
