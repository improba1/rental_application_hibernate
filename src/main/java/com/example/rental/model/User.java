package com.example.rental.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "users_hib")
public class User {

    public User(){}

    public User(String login, String password, String role){
        this.login = login;
        this.password = password;
        this.role = role;
    }

    @Id
    @GeneratedValue
    private int id;

    @Column(unique = true, nullable = false)
    private String login;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String role;

    // Getters and setters omitted for brevity
    public String toString(){
        return "login: " + login + ", role: " + role + '\n';
    }
}
