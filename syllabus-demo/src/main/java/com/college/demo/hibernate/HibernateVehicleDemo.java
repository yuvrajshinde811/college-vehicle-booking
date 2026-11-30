package com.college.demo.hibernate;

import com.college.demo.entity.VehicleEntity;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

/**
 * Standalone Hibernate 6 demonstration showing:
 * 1. SessionFactory configuration (with env-var credential override)
 * 2. Entity CRUD (persist, find, merge, remove)
 * 3. HQL query
 * 4. Criteria API query
 * 5. First-level Session cache behavior
 */
public class HibernateVehicleDemo {

    public static void main(String[] args) {
        Configuration cfg = new Configuration().configure("hibernate.cfg.xml");
        overrideFromEnv(cfg);

        try (SessionFactory sessionFactory = cfg.buildSessionFactory()) {
            Integer createdId;

            // 1. CREATE (persist)
            try (Session session = sessionFactory.openSession()) {
                Transaction tx = session.beginTransaction();
                VehicleEntity vehicle = new VehicleEntity();
                vehicle.setVehicleNumber("MH12HIB001");
                vehicle.setVehicleModel("Force Traveller Demo");
                vehicle.setVehicleType("Van");
                vehicle.setSeatingCapacity(14);
                vehicle.setAvailabilityStatus("AVAILABLE");
                session.persist(vehicle);
                tx.commit();
                createdId = vehicle.getVehicleId();
                System.out.println("Created Vehicle ID via Hibernate: " + createdId);
            }

            // 2. READ + First-level Session cache demo (second find hits cache, no second SQL)
            try (Session session = sessionFactory.openSession()) {
                VehicleEntity firstRead = session.find(VehicleEntity.class, createdId);
                VehicleEntity cachedRead = session.find(VehicleEntity.class, createdId);
                System.out.println("Same object from Session first-level cache? " + (firstRead == cachedRead));

                // 3. HQL query
                List<VehicleEntity> availableVehicles = session
                        .createQuery("FROM VehicleEntity v WHERE v.availabilityStatus = :status ORDER BY v.vehicleId",
                                VehicleEntity.class)
                        .setParameter("status", "AVAILABLE")
                        .list();
                System.out.println("HQL available vehicles count: " + availableVehicles.size());

                // 4. Criteria API query
                CriteriaBuilder cb = session.getCriteriaBuilder();
                CriteriaQuery<VehicleEntity> cq = cb.createQuery(VehicleEntity.class);
                Root<VehicleEntity> root = cq.from(VehicleEntity.class);
                cq.select(root).where(cb.ge(root.get("seatingCapacity"), 10));
                List<VehicleEntity> largeVehicles = session.createQuery(cq).list();
                System.out.println("Criteria API (seats >= 10) count: " + largeVehicles.size());
            }

            // 5. UPDATE (merge) and DELETE (remove) to keep table clean
            try (Session session = sessionFactory.openSession()) {
                Transaction tx = session.beginTransaction();
                VehicleEntity found = session.find(VehicleEntity.class, createdId);
                found.setVehicleModel("Force Traveller Updated");
                session.merge(found);
                session.remove(found);
                tx.commit();
                System.out.println("Updated and cleaned up demo vehicle ID: " + createdId);
            }
        }
    }

    private static void overrideFromEnv(Configuration cfg) {
        String url = System.getenv("CVB_DB_URL");
        String user = System.getenv("CVB_DB_USER");
        String password = System.getenv("CVB_DB_PASSWORD");
        if (url != null && !url.isBlank()) {
            cfg.setProperty("hibernate.connection.url", url);
        }
        if (user != null && !user.isBlank()) {
            cfg.setProperty("hibernate.connection.username", user);
        }
        if (password != null) {
            cfg.setProperty("hibernate.connection.password", password);
        } else {
            throw new IllegalStateException("Set CVB_DB_PASSWORD environment variable before running HibernateVehicleDemo.");
        }
    }
}
