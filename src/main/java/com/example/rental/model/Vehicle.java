package com.example.rental.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "vehicles_hib")
public class Vehicle {

    public Vehicle(){}

    public Vehicle(double price, int year, String model, String brand, String extra, String category, String type, boolean is_rented){
        this.price = price;
        this.year = year;
        this.model= model;
        this.brand = brand;
        this.extra = extra;
        this.category = category;
        this.type = type;
        this.isRented = is_rented;
    }
    @Id
    @GeneratedValue
    private int id;

    private double price;
    private int year;
    private String model;
    private String brand;
    private String extra;
    private String category;
    private String type;
    
    @Column(name = "is_rented")
    private boolean isRented;

    // Getters and setters omitted for brevity

    // public int getId(){
    //     return id;
    // }
    public String toString(){
        return "type: " + type + ", brand: " + brand + ", model: " + model + ", year: " + year + ", price: " + price + ", id: " + id + ", is_rented: " + isRented +'\n';
    }
}
