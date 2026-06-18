package com.example.rental.repositories;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.example.rental.app.InputScanner;
import com.example.rental.config.HibernateUtil;
import com.example.rental.model.Archive;
import com.example.rental.model.User;
import com.example.rental.model.UserRentals;
import com.example.rental.model.Vehicle;

public class VehicleRepository{
    private List<Vehicle> vehicles = new ArrayList<>();

    public VehicleRepository(){
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        try {
            transaction = session.beginTransaction();
            List<Vehicle> VehicleList = session.createQuery("FROM Vehicle", Vehicle.class).getResultList();
            vehicles.addAll(VehicleList);
            transaction.commit();
        } catch (Exception e) {
            System.out.println("Error in loading vehicles (VehicleRepo): " + e.getMessage());
        } finally {
            session.close();
        }
    }

    public Vehicle addVehicle(String type){
        Vehicle vehicle;
        String brand, model, extra, category = "B", year, price;

        System.out.println("Enter brand (or exit): ");
        brand = InputScanner.SCANNER.nextLine();
        if (brand.equalsIgnoreCase("exit")) {
            return null;
        }
        System.out.println("Enter model (or exit): ");
        model = InputScanner.SCANNER.nextLine();
        if(model.equalsIgnoreCase("exit")) {
            return null;
        }
        System.out.println("Enter year (or exit): ");
        year = InputScanner.SCANNER.nextLine();
        boolean is_ok = checkValid(year);
        if(!is_ok){
            return null;
        }
        System.out.println("Enter price (or exit): ");
        price = InputScanner.SCANNER.nextLine();
        is_ok = checkValid(price);
        if(!is_ok){
            return null;
        }
        System.out.println("Enter extra information (or exit): ");
        extra = InputScanner.SCANNER.nextLine();
        if(extra.equalsIgnoreCase("exit")){
            return null;
        }
        if(type.equalsIgnoreCase("motorcycle")){
            category = getCategory();
            if(category.equalsIgnoreCase("exit")){
                return null;
            }
        }
        //double price, int year, String model, String brand, String extra, String category, String type, boolean is_rented
        vehicle = new Vehicle(Double.parseDouble(price), Integer.parseInt(year), model, brand, extra, category, type, false);
        Session session = HibernateUtil.getSessionFactory().openSession();
        try{
            Transaction transaction = session.beginTransaction();
            session.persist(vehicle);
            transaction.commit();
            vehicles.add(vehicle);
            System.out.println("Vehicle added");
        }catch (Exception e){
            System.out.println("Error in adding vehicle (VehicleRepo): " + e.getMessage());
        }finally{
            session.close();
        }
        return vehicle;
    }

    public Vehicle removeVehicle(int id){
        Vehicle vehicle = getVehicleById(id);
        if(vehicle.isRented()){
            System.out.println("This vehicle is rented!");
            return null;
        }
        Session session = HibernateUtil.getSessionFactory().openSession();
        try{
            Transaction transaction = session.beginTransaction();
            
            List<Archive> archive = session.createQuery(
            "FROM Archive a WHERE vehicleId = :vehicleId", Archive.class)
            .setParameter("vehicleId", id)
            .getResultList();

            for(Archive a: archive){
                session.remove(a);
            }

            session.remove(vehicle);
            transaction.commit();
            vehicles.remove(vehicle);
            System.out.println("Vehicle removed");
        }catch (Exception e){
            System.out.println("Error in removing vehicle (VehicleRepo): " + e.getMessage());
        }finally{
            session.close();
        }
        return vehicle;
    }

    public Vehicle getVehicleById(int id){
        for (Vehicle v: vehicles){
            if(v.getId() == id){
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> getVehicles(){
        return vehicles;
    }

    public void getVehicleInformation(int id){
        System.out.print(vehicles.toString());
    }

    public void getVehiclesInformation(){
        for(Vehicle v: vehicles){
            System.out.print(v.toString());
        }
    }

    private String getCategory(){
        String category;
        System.out.println("Enter category (or exit): ");
        category = InputScanner.SCANNER.nextLine();
        if(category.equalsIgnoreCase("exit")) {
            return category;
        }else if(!category.equals("A") && !category.equals("A1") && !category.equals("A2") ) {
            while(true){
                System.out.println("Please enter a valid category (A, A1, A2)");
                category = InputScanner.SCANNER.nextLine();
                if(category.equalsIgnoreCase("exit")) {
                    return category;
                }
                if(!category.equals("A") && !category.equals("A1") && !category.equals("A2") ){
                    continue;
                }
                break;
            }
        }
        return category;
    }

    private boolean checkValid(String data){
        if(data.equalsIgnoreCase("exit")) {
            return false;
        }
        try{
            Integer.parseInt(data);
            return true;
        }catch (NumberFormatException e){
            System.out.println("Invalid data");
            while(true) {
                System.out.println("Enter data");
                data = InputScanner.SCANNER.nextLine();
                if(data.equalsIgnoreCase("exit")) {
                    return false;
                }
                try{
                    Integer.parseInt(data);
                }catch (NumberFormatException e1) {
                    System.out.println("Invalid data");
                    continue;
                }
                return true;
            }
        }
    }

}