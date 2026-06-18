package com.example.rental.config;

import com.example.rental.model.Archive;
import com.example.rental.model.User;
import com.example.rental.model.UserRentals;
import com.example.rental.model.Vehicle;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration()
                .configure()
                .addAnnotatedClass(User.class)
                .addAnnotatedClass(Vehicle.class)
                .addAnnotatedClass(Archive.class)
                .addAnnotatedClass(UserRentals.class)
                .buildSessionFactory();
        } catch (Throwable ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
