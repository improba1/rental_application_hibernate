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
@Table(name = "archive_hib")
public class Archive {

    public Archive(){}

    public Archive(User user, Vehicle vehicle, LocalDateTime time){
        //user1, vehicle1, LocalDateTime.now(), LocalDateTime.now().plusHours(2));
        this.rentedAt = time;
        this.vehicleId = vehicle.getId();
        this.user = user;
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

    // Getters and setters omitted for brevity
}
