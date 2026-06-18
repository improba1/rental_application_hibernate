package com.example.rental.app;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Consumer;

import com.example.rental.authentication.AuthService;
import com.example.rental.model.User;
import com.example.rental.model.Vehicle;
import com.example.rental.repositories.RentalRepository;
import com.example.rental.repositories.VehicleRepository;

import jakarta.persistence.criteria.CriteriaBuilder.In;

import com.example.rental.repositories.UserRepository;

public class CommandProcessor {
    private VehicleRepository vehicleRepository;
    private UserRepository userRepository;
    private RentalRepository rentalRepository;
    private AuthService authService;
    private Map<String, Consumer<User>> commands = new HashMap<>();

    public CommandProcessor(VehicleRepository vehicleRepository, UserRepository userRepository){
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.rentalRepository = new RentalRepository(vehicleRepository, userRepository);
        this.authService = new AuthService(userRepository);

        commands.put("add vehicle", user -> {
            if(user.getRole().equals("ADMIN")){
                System.out.println("Enter a type of vehicle: ");
                String type = InputScanner.SCANNER.nextLine();
                Vehicle vehicle = vehicleRepository.addVehicle(type);
                if(vehicle != null)
                rentalRepository.addAvailableVehicle(vehicle);
            }else{
                System.out.println("You don't have access");
            }
        });

        commands.put("rent vehicle", user->{
                rentalRepository.rentVehicle(user.getLogin());
        });

        commands.put("return vehicle", user->{
            rentalRepository.returnVehicle(user.getLogin());
        });

        commands.put("remove vehicle", user->{
            if(user.getRole().equals("ADMIN")){
                System.out.println("Enter id of vehicle you want remove: ");
                int id = InputScanner.SCANNER.nextInt();
                InputScanner.SCANNER.nextLine();
                Vehicle vehicle = vehicleRepository.removeVehicle(id);
                if(vehicle != null){
                    rentalRepository.removeAvailableVehicles(vehicle);
                }else{
                    System.out.println("Vehicle = null");
                }
            }else{
                System.out.println("You don't have access");
            }
        });

        commands.put("get users", user->{
            if(user.getRole().equals("ADMIN")){
                userRepository.getUsersInformation();
            }else{
                System.out.println("You don't have access");
            }
        });

        commands.put("get user", user->{
            userRepository.getUserInformation(user.getLogin());
        }); 

        commands.put("get vehicle", user->{
            System.out.println("Enter id of vehicle: ");
            int id = InputScanner.SCANNER.nextInt();
            InputScanner.SCANNER.nextLine();
            vehicleRepository.getVehicleInformation(id);        
        });

        commands.put("get vehicles", user ->{
            if(user.getRole().equals("ADMIN")){
                vehicleRepository.getVehiclesInformation();
            }else{
                for(Vehicle v: vehicleRepository.getVehicles()){
                    if(!v.isRented())
                    vehicleRepository.getVehicleInformation(v.getId());
                }
            }
        });

        commands.put("help", user ->{
            for (String command : commands.keySet()) { 
                System.out.println("- " + command);
            }
        });

        commands.put("remove user", user ->{
            if(user.getRole().equals("ADMIN")){
                System.out.println("Enter login of user: ");
                String login = InputScanner.SCANNER.nextLine();
                userRepository.removeUser(login);
            }else{
                System.out.println("You don't have access");
            }
        });
    }

    public void processCommand(String instruction, User user) {
        commands.getOrDefault(instruction, u -> System.out.println("Command not found (enter help to see all commands)"))
                .accept(user);
    }
}
