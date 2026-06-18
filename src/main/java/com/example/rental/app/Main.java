package com.example.rental.app;

import org.mindrot.jbcrypt.BCrypt;

import com.example.rental.authentication.AuthService;
import com.example.rental.model.User;
import com.example.rental.repositories.UserRepository;
import com.example.rental.repositories.VehicleRepository;

public class Main {
    public static void main(String[] args) {
        VehicleRepository vehicleRepository = new VehicleRepository();
        UserRepository userRepository = new UserRepository(vehicleRepository);
        
        User user = null;

        while(true) {
            AuthService authService = new AuthService(userRepository);
            String login;
            System.out.println("Enter login:");
            login = InputScanner.SCANNER.nextLine();
            user = authService.checkLogin(login);
            if (user == null) {
                System.out.println("Error: user = null");
                return;
            }
            break;
        }

        CommandProcessor commandProcessor = new CommandProcessor(vehicleRepository, userRepository);
        while(true){
            System.out.println("Enter instruction: ");
            String instruction = InputScanner.SCANNER.nextLine(); 
            commandProcessor.processCommand(instruction, user);
        }
    }
    
}
