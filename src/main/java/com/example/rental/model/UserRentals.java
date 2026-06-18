package com.example.rental.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "user_rentals_hib")
public class UserRentals {

    public UserRentals(){}

    public UserRentals(User user, int vehicleId, LocalDateTime time){
        this.user = user;
        this.vehicleId = vehicleId;
        this.rentedAt = time;
    }
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "login", referencedColumnName = "login", nullable = false)
    private User user;

    @Column(name = "vehicle_id", nullable = false)
    private int vehicleId;

    @Column(name = "rented_at", nullable = false)
    private LocalDateTime rentedAt;

}
