package org.example.authservice.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;
import java.util.UUID;

@Entity
@Table(name="Users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy =GenerationType.UUID)
    private UUID id;
    @Column(nullable = false,unique = true)
    private String email;
    private String password_hash;
    @Column(name="status")
    private UserStatus status;
    private Timestamp created_at;
    public User(String email,String password_hash,UserStatus status,Timestamp created_at){
        this.email=email;
        this.password_hash=password_hash;
        this.status=status;
        this.created_at=created_at;
    }

    public User() {

    }
}
