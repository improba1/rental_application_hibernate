package com.example.rental.repositories;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.example.rental.app.InputScanner;
import com.example.rental.config.HibernateUtil;
import com.example.rental.model.Archive;
import com.example.rental.model.UserRentals;
import com.example.rental.model.Vehicle;

public class RentalRepository {
    private ArrayList<Vehicle> availableVehicles = new ArrayList<>();
    private VehicleRepository vehicleRepository;
    private UserRepository userRepository;

    
    public void removeAvailableVehicles(Vehicle vehicle){
        availableVehicles.remove(vehicle);
    }

    public void addAvailableVehicle(Vehicle vehicle){
        availableVehicles.add(vehicle);
    }

    public RentalRepository(VehicleRepository vehicleRepository, UserRepository userRepository){
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        
        for(Vehicle v: vehicleRepository.getVehicles()){
            if(!v.isRented()){
                availableVehicles.add(v);
            }
        }
    }
    
    public void rentVehicle(String login){
        if(availableVehicles.isEmpty()){
            System.out.println("No vehicles available");
            return;
        }
        System.out.println("Which vehicle you want to rent? (0 - back)");
        for(int i =0;i<availableVehicles.size();i++){
            Vehicle v = availableVehicles.get(i);
            System.out.print(i+1 + ". " + v.toString());
        }
        int choice = proccessChoice(availableVehicles.size());
        if(choice == 0) return;
        Vehicle selectedVehicle = availableVehicles.get(choice - 1);
        LocalDateTime time = LocalDateTime.now();
        UserRentals userRental = new UserRentals(userRepository.getUserByLogin(login), selectedVehicle.getId(), time);
        availableVehicles.remove(selectedVehicle);
        selectedVehicle.setRented(true);
        Session session = HibernateUtil.getSessionFactory().openSession();
        try {
            Transaction transaction = session.beginTransaction();

            session.persist(userRental);
        
            Archive archive = new Archive(userRepository.getUserByLogin(login), selectedVehicle, time);
            session.persist(archive);
            //transaction.commit();

            Vehicle vehicle = session.get(Vehicle.class, selectedVehicle.getId());
            if (vehicle != null) {
                vehicle.setRented(true); // или false — в зависимости от ситуации
                session.persist(vehicle); // Hibernate 6+
                System.out.println("Rental status was updated");
            } else {
                System.out.println("Vehicle is not found");
            }
            transaction.commit();
        } catch (Exception e) {
            System.out.println("Error in renting vehicle (RentalRepo): " + e.getMessage());
        } finally {
            session.close();
        }
    }

    public void returnVehicle(String login){
        ArrayList<Vehicle> user_vehicles = new ArrayList<>();
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<UserRentals> vehicles = session.createQuery(
        "FROM UserRentals a WHERE a.user.login = :login", UserRentals.class)
        .setParameter("login", login)
        .getResultList();

        // Получаем транспорт из этих записей
        for (UserRentals rented_vehicle : vehicles) {
            Vehicle vehicle = vehicleRepository.getVehicleById(rented_vehicle.getVehicleId());
            user_vehicles.add(vehicle);
        }

        if(user_vehicles.isEmpty()){
            System.out.println("No vehicles available");
            return;
        }

        System.out.println("Which vehicle you want to return? (0 - back)");
        for(int i =0;i<user_vehicles.size();i++){
            Vehicle v = user_vehicles.get(i);
            System.out.print(i+1 + ". " + v.toString());
        }
        int choice = proccessChoice(user_vehicles.size());
        if(choice == 0) return;
        Vehicle selectedVehicle = user_vehicles.get(choice - 1);
        availableVehicles.add(selectedVehicle);
        selectedVehicle.setRented(false);
        try{
            Transaction transaction = session.beginTransaction();
            UserRentals rental = session.createQuery(
                "FROM UserRentals WHERE vehicleId = :vehicleId", UserRentals.class)
                .setParameter("vehicleId", selectedVehicle.getId())
                .uniqueResult();
            if (rental != null) {
                session.remove(rental); // Hibernate 6: remove() вместо delete()
                System.out.println("Rental was deleted");
            } else {
                System.out.println("Rental was not found");
            }
            Vehicle vehicle = session.get(Vehicle.class, selectedVehicle.getId());
            if (vehicle != null) {
                vehicle.setRented(false); // или false — в зависимости от ситуации
                session.persist(vehicle); // Hibernate 6+
                System.out.println("Rental status was updated");
            } else {
                System.out.println("Vehicle is not found");
            }
            transaction.commit();
        }catch(Exception e){
            System.out.println("Error in returning vehicle (RentalRepo): "+ e.getMessage());
        }finally{
            session.close();
        }
    }

    private int proccessChoice(int size){
        while(true){
            try{
                int choice = InputScanner.SCANNER.nextInt();
                InputScanner.SCANNER.nextLine();
                if(choice == 0){
                    return 0;
                }
                else if(choice >= 1 && choice <= size) {
                    return choice;
                }
                else{
                    System.out.println("Invalid choice \nEnter valid choice (1 - " + availableVehicles.size() + ")");
                }
            }catch (Exception e){
                System.out.println("Error: invalid choice \n Enter valid choice (1 - " + availableVehicles.size() + ")");
            }
        }
    }
}

//Archive archive1 = new Archive(user1, vehicle1, LocalDateTime.now(), LocalDateTime.now().plusHours(2)); // пользователь арендует автомобиль
// Archive archive2 = new Archive(user2, vehicle2, LocalDateTime.now().minusDays(1), LocalDateTime.now().minusDays(1).plusHours(5)); // админ арендует мотоцикл

// // Сохраняем записи аренды в базе
// session.save(archive1);
// session.save(archive2);