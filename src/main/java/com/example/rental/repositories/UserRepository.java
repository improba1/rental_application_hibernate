package com.example.rental.repositories;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.example.rental.config.HibernateUtil;
import com.example.rental.model.Archive;
import com.example.rental.model.User;
import com.example.rental.model.UserRentals;
import com.example.rental.model.Vehicle;

public class UserRepository {
    private List<User> users = new ArrayList<>();
    private VehicleRepository vehicleRepository;

    public UserRepository(VehicleRepository vehicleRepository){
        this.vehicleRepository = vehicleRepository;

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<User> userList = session.createQuery("FROM User", User.class).getResultList();
            users.addAll(userList);
            transaction.commit();
        } catch (Exception e) {
            System.out.println("Error in loading users (UserRepo): " + e.getMessage());
        } finally {
            session.close();
        }
    }
    
    public List<User> getUsers(){
        return users;
    }

    public User getUserByLogin(String login){
        for(User u: users){
            if(u.getLogin().equals(login)){
                return u;
            }
        }
        return null;
    }

    public void addUser(User user){
        Session session = HibernateUtil.getSessionFactory().openSession();
        try{
            Transaction transaction = session.beginTransaction();
            session.persist(user);
            transaction.commit();
            users.add(user);
            System.out.println("User saved");
        }catch (Exception e){
            System.out.println("Error in adding user (UserRepo): " + e.getMessage());
        }finally{
            session.close();
        }
    }

    public void removeUser(String login){
        Session session = HibernateUtil.getSessionFactory().openSession();
        try{
            Transaction transaction = session.beginTransaction();

            List<Archive> archive = session.createQuery(
            "FROM Archive a WHERE a.user.login = :login", Archive.class)
            .setParameter("login", login)
            .getResultList();

            for(Archive a: archive){
                session.remove(a);
                System.out.println("Deleting user's information from archive");
            }
            
            User user = getUserByLogin(login);
            if(user == null){
                System.out.println("Error user = null (removeUser)");
                return;
            }
            User a_user = session.merge(user);
            session.remove(a_user);
            transaction.commit();
            users.remove(user);
            System.out.println("User removed");
        }catch (Exception e){
            System.out.println("Error in removing user (UserRepo): " + e.getMessage());
        }finally{
            session.close();
        }
    }

    public void getUsersInformation(){
        for(User u: users){
            Session session = HibernateUtil.getSessionFactory().openSession();
            List<UserRentals> vehicles = session.createQuery(
            "FROM UserRentals a WHERE a.user.login = :login", UserRentals.class)
            .setParameter("login", u.getLogin())
            .getResultList();
            System.out.print(u.toString());
            for(UserRentals ur: vehicles){
                for(Vehicle v: vehicleRepository.getVehicles()){
                    if(v.getId() == ur.getVehicleId()){
                        System.out.print('\t' + v.toString());
                    }
                }
            }
            session.close();
        }
    }

    public void getUserInformation(String login){
        System.out.print(getUserByLogin(login).toString());
    }
}
